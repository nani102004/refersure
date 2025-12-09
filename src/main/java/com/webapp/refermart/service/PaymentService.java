package com.webapp.refermart.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import com.webapp.refermart.constant.ParameterStoreKeys;
import com.webapp.refermart.context.UserContextProvider;
import com.webapp.refermart.controller.request.PaymentPayloadDTO;
import com.webapp.refermart.controller.request.PaymentRequestDTO;
import com.webapp.refermart.controller.response.PaymentResponseDTO;
import com.webapp.refermart.dao.PaymentDAO;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.model.PaymentStatus;
import com.webapp.refermart.model.ddb.Payment;
import com.webapp.refermart.model.ddb.SubscriptionPlan;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
@Slf4j
public class PaymentService {
    private final RazorpayClient razorpayClient;
    private final PaymentDAO paymentDAO;
    private final ParameterStoreService parameterStoreService;
    private final SubscriptionService subscriptionService;

    public PaymentService(RazorpayClient razorpayClient, PaymentDAO paymentDAO, ParameterStoreService parameterStoreService, SubscriptionService subscriptionService) {
        this.razorpayClient = razorpayClient;
        this.paymentDAO = paymentDAO;
        this.parameterStoreService = parameterStoreService;
        this.subscriptionService = subscriptionService;
    }

    private String generatePaymentId() {
        return UUID.randomUUID().toString();
    }

    public PaymentResponseDTO createOrder(@Valid PaymentRequestDTO paymentRequestDTO) {
        String userId = UserContextProvider.getUserIdOrException();
        String currency = paymentRequestDTO.isInternational() ? "USD" : "INR";
        SubscriptionPlan subscriptionPlan = subscriptionService.getSubscriptionPlan(paymentRequestDTO.getPlanId());
        double amount = paymentRequestDTO.isInternational() ? subscriptionPlan.getCostInUSD() : subscriptionPlan.getCostInINR();
        int razorpayAmount = (int) (amount * 100);
        String paymentId = generatePaymentId();

        JSONObject options = new JSONObject();
        options.put("amount", razorpayAmount);
        options.put("currency", currency);
        options.put("receipt", paymentId);

        try {
            Order order = razorpayClient.orders.create(options);
            String orderId = order.get("id");

            if (orderId == null || orderId.isEmpty()) {
                throw new ServiceException("Failed to create Razorpay order: Missing order ID.");
            }


            Payment payment = Payment.builder()
                .userId(userId)
                .orderId(orderId)
                .paymentId(paymentId)
                .planId(subscriptionPlan.getPlanId())
                .amount(amount)
                .currency(currency)
                .status(PaymentStatus.PENDING)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

            paymentDAO.create(payment);

            return PaymentResponseDTO.builder()
                .orderId(orderId)
                .amount(razorpayAmount)
                .currency(currency)
                .key(parameterStoreService.getParameterValue(ParameterStoreKeys.RAZORPAY_KEY_ID))
                .build();
        } catch (RazorpayException e) {
            throw new ServiceException("Failed to create order with Razorpay", e);
        }
    }


    public Payment getPaymentByOrderIdOrException(final String orderId) {
        return paymentDAO.getPaymentByOrderId(orderId)
            .orElseThrow(
                () -> new InvalidInputException("Failed to get payment by order ID: " + orderId)
            );
    }

    public Boolean verifyOrder(Map<String, String> paymentDetails) {
        String razorpay_payment_id = paymentDetails.get("razorpay_payment_id");
        String razorpay_order_id = paymentDetails.get("razorpay_order_id");
        String razorpay_signature = paymentDetails.get("razorpay_signature");

       final Payment payment = getPaymentByOrderIdOrException(razorpay_order_id);
        if (payment.getStatus() == PaymentStatus.PAID) {
            log.info("Payment already verified for orderId={}, transactionId={}", razorpay_order_id, payment.getTransactionId());
            return true;
        }

        JSONObject options = new JSONObject();
        options.put("razorpay_order_id", razorpay_order_id);
        options.put("razorpay_payment_id", razorpay_payment_id);
        options.put("razorpay_signature", razorpay_signature);
        try {
            boolean status = Utils.verifyPaymentSignature(options, parameterStoreService.getParameterValue(ParameterStoreKeys.RAZORPAY_KEY_SECRET));
            payment.setTransactionId(razorpay_payment_id);
            payment.setStatus(status ? PaymentStatus.PAID : PaymentStatus.FAILED);
            payment.setUpdatedAt(Instant.now());
            paymentDAO.update(payment);
            if (status) {
                subscriptionService.handlePlanPurchase(payment.getPlanId(), payment.getUserId());
            }
            return status;
        } catch (RazorpayException e) {
            throw new ServiceException("Failed to create order with Razorpay", e);
        }
    }

    public void updateFromPayload(String razorpaySignature, String payload) {
        try {
            boolean isValid = Utils.verifyWebhookSignature(
                payload,
                razorpaySignature,
                parameterStoreService.getParameterValue(ParameterStoreKeys.RAZORPAY_WEBHOOK_SECRET)
            );

            if (!isValid) {
                throw new InvalidInputException("Invalid webhook signature");
            }


            ObjectMapper objectMapper = new ObjectMapper();
            PaymentPayloadDTO payloadDTO = objectMapper.readValue(payload, PaymentPayloadDTO.class);

            switch (payloadDTO.event) {
                case "order.paid":
                    handleOrderPaid(payloadDTO);
                    break;

                case "payment.failed":
                    handlePaymentFailed(payloadDTO);
                    break;

                default:
                    log.info("Unhandled Razorpay event type: {}", payloadDTO.event);
                    break;
            }

        } catch (Exception e) {
            log.error("Error processing Razorpay webhook: {}", e.getMessage(), e);
        }
    }

    private void handlePaymentFailed(PaymentPayloadDTO payloadDTO) {
        String orderId = payloadDTO.payload.payment.entity.order_id;
        String transactionId = payloadDTO.payload.payment.entity.id;
        Payment payment = getPaymentByOrderIdOrException(orderId);
        if (payment.getStatus() == PaymentStatus.PAID) {
            log.info("Webhook ignored - Payment already PAID, failure ignored for orderId={}", orderId);
            return;
        }
        payment.setTransactionId(transactionId);
        payment.setStatus(PaymentStatus.FAILED);
        payment.setUpdatedAt(Instant.now());
        paymentDAO.update(payment);
    }

    private void handleOrderPaid(PaymentPayloadDTO payloadDTO) {
        String orderId = payloadDTO.payload.order.entity.id;
        String status = payloadDTO.payload.order.entity.status;
        String transactionId = payloadDTO.payload.payment.entity.id;
        Payment payment = getPaymentByOrderIdOrException(orderId);
        if (payment.getStatus() == PaymentStatus.PAID) {
            log.info("Webhook ignored - Payment already marked PAID for orderId={}", orderId);
            return;
        }
        payment.setTransactionId(transactionId);
        boolean createSubscription = false;
        if (Objects.equals(status, "paid")) {
            payment.setStatus(PaymentStatus.PAID);
            createSubscription = true;
        } else {
            payment.setStatus(PaymentStatus.PENDING);
        }
        payment.setUpdatedAt(Instant.now());
        paymentDAO.update(payment);
        if (createSubscription) {
            subscriptionService.handlePlanPurchase(payment.getPlanId(), payment.getUserId());
        }
    }
}

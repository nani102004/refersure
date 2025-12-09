package com.webapp.refermart.controller;

import com.webapp.refermart.controller.request.PaymentRequestDTO;
import com.webapp.refermart.controller.response.PaymentResponseDTO;
import com.webapp.refermart.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.webapp.refermart.constant.SecurityConstants.PAYMENT_ENDPOINT_PREFIX;

import java.util.Map;

@RestController
@RequestMapping(PAYMENT_ENDPOINT_PREFIX)
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create")
    public ResponseEntity<PaymentResponseDTO> createOrder(@RequestBody @Valid PaymentRequestDTO paymentRequestDTO) {
        PaymentResponseDTO paymentResponseDTO = paymentService.createOrder(paymentRequestDTO);
        return ResponseEntity.ok(paymentResponseDTO);
    }

    @PostMapping("/verify")
    public ResponseEntity<Boolean> verifyPayment(@RequestBody Map<String, String> paymentDetails) {
        Boolean success = paymentService.verifyOrder(paymentDetails);
        return ResponseEntity.ok(success);
    }

    // TODO: add this endpoint to razorpay webhook setup
    @PostMapping("/public/razorpay")
    public ResponseEntity<Void> razorpayWebhook(@RequestHeader(value = "x-razorpay-signature") String razorpaySignature, @RequestBody String payload) {
        paymentService.updateFromPayload(razorpaySignature, payload);
        return ResponseEntity.ok().build();
    }
}

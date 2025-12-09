package com.webapp.refermart.dao;

import com.webapp.refermart.model.ddb.Payment;
import com.webapp.refermart.tableMetadata.PaymentMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PaymentDAO extends AbstractDBDAO<Payment> {
    @Autowired
    public PaymentDAO(final DBStoreFactory dbStoreFactory) {
        super(dbStoreFactory.getStore(Payment.class));
    }

    public Optional<Payment> getPaymentByOrderId(final String orderId) {
        return getFromIndex(orderId, PaymentMetadata.orderIdIndexName);
    }
}

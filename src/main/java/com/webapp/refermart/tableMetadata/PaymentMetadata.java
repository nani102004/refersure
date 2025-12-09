package com.webapp.refermart.tableMetadata;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PaymentMetadata {
    public static final String orderIdIndexName = "orderId-index";
    public static final String transactionIdIndexName = "transactionId-index";
}

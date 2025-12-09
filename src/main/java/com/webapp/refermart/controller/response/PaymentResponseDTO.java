package com.webapp.refermart.controller.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentResponseDTO {
    private String orderId;
    private Integer amount;
    private String currency;
    private String key;
}

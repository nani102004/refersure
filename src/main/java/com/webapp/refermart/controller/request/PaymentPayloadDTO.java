package com.webapp.refermart.controller.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

@Data
@NoArgsConstructor
public class PaymentPayloadDTO {
    public String entity;
    public String account_id;
    public String event;
    public ArrayList<String> contains;
    public Payload payload;
    public int created_at;

    @Data
    @NoArgsConstructor
    public static class Payload {
        public Payment payment;
        public Order order;

        @Data
        @NoArgsConstructor
        public static class Payment {
            public Entity entity;
        }

        @Data
        @NoArgsConstructor
        public static class Order {
            public Entity entity;
        }
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Entity {
        public String id;
        public String entity;
        public int amount;
        public String currency;
        public String status;
        public String order_id;
        public Object invoice_id;
        public boolean international;
        public String method;
        public int amount_refunded;
        public Object refund_status;
        public boolean captured;
        public Object description;
        public String email;
        public String contact;
        public int fee;
        public int tax;
        public Object error_code;
        public Object error_description;
        public int created_at;
        public int amount_paid;
        public int amount_due;
        public String receipt;
        public Object offer_id;
        public int attempts;
    }
}

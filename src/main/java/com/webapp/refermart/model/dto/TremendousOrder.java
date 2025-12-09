package com.webapp.refermart.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TremendousOrder {
    private Payment payment;
    private Reward reward;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Payment {
        @JsonProperty("funding_source_id")
        private String fundingSourceId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Reward {
        private Value value;
        private Delivery delivery;
        private Recipient recipient;
        @JsonProperty("campaign_id")
        private String campaignId;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Value {
            private double denomination;
            @JsonProperty("currency_code")
            private String currencyCode;
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Delivery {
            private String method;
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Recipient {
            private String name;
            private String email;
        }
    }
}


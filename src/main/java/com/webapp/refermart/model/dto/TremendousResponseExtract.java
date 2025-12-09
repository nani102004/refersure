package com.webapp.refermart.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TremendousResponseExtract {
    private String orderId;
    private String rewardId;
    private String rewardCreatedAt;
}

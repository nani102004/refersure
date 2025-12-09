package com.webapp.refermart.controller.request;

import com.webapp.refermart.model.InvestigationStatus;
import lombok.Data;

@Data
public class InvestigationStatusUpdateDTO {
    private InvestigationStatus status;
    private Boolean isVerified;
}

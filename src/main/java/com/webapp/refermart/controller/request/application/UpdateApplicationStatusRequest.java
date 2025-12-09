package com.webapp.refermart.controller.request.application;

import com.webapp.refermart.model.Status;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateApplicationStatusRequest {

    @NotNull(message = "Status is required")
    private Status status;
}

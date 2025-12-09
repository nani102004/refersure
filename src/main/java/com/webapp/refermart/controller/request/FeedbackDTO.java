package com.webapp.refermart.controller.request;

import com.webapp.refermart.model.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FeedbackDTO {

    @NotBlank
    private String feedback;

    @NotNull
    private UserRole userCurrentRole;

}
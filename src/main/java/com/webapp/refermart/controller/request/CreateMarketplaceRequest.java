package com.webapp.refermart.controller.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;


@Data
public class CreateMarketplaceRequest {
    @NotEmpty(message = "companyList cannot be empty")
    @Size(min = 1, message = "At least one company must be provided")
    private List<@NotBlank(message = "Company name cannot be blank") String> companyIdList;
}


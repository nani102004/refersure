package com.webapp.refermart.controller.request.referrer;

import com.neovisionaries.i18n.CountryCode;
import com.webapp.refermart.model.Discipline;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateReferrerProfileRequest {

    @Size(min = 2, max = 50)
    private String name;

    @NotBlank
    private String companyId;

    @NotBlank
    @Email
    private String workEmailId;

    @NotNull
    private CountryCode countryCode;

    @NotNull
    private Discipline discipline;

    private String phoneNumber;

    private Integer applicationsPerWeek;
}

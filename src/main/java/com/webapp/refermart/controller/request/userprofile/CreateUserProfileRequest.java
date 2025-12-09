package com.webapp.refermart.controller.request.userprofile;

import com.neovisionaries.i18n.CountryCode;
import com.webapp.refermart.model.Discipline;
import com.webapp.refermart.model.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.util.Set;

@Data
public class CreateUserProfileRequest {

    @NotBlank
    @Size(min = 10, max = 10)
    private String userId;

    @NotBlank
    @Email
    private String emailId;

    @NotBlank
    @Size(min = 2, max = 50)
    private String name;

    private Discipline discipline;

    private CountryCode countryCode;

    private Set<UserRole> userRoles;

    @URL
    private String linkedInUrl;

}
package com.webapp.refermart.controller.response;

import com.neovisionaries.i18n.CountryCode;
import com.webapp.refermart.model.Discipline;
import com.webapp.refermart.model.UserRole;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Set;

@Data
@Builder
public class UserDTO {
    private String userId;
    private String emailId;
    private String name;
    private Discipline discipline;
    private CountryCode countryCode;
    private Set<UserRole> userRoles;
    private String phoneNumber;
    private String companyId;
    private String workEmailId;
    private Boolean workEmailVerified;
    private Integer maxRequestsPerWeek;
    private String linkedInUrl;
    private String resumeId;
    private String resumeUrl;
    private Integer marketplaceQuota;
    private String writeUp;
    private Instant lastLoginAt;
    private Long referralQuota;
    private Long boostQuota;
}

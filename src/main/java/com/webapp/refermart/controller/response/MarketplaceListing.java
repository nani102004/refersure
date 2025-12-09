package com.webapp.refermart.controller.response;

import com.webapp.refermart.model.Discipline;
import com.webapp.refermart.model.MarketplaceStatus;
import lombok.Builder;

import java.util.List;

@Builder
public record MarketplaceListing(
    String marketplaceListingId,
    String companyId,
    MarketplaceStatus status,
    String resumeId,
    String writeUp,
    String name,
    String emailId,
    String phoneNumber,
    Discipline discipline,
    String linkedInUrl,
    Double totalYearsOfExperience,
    List<String> companies,
    List<String> institutes,
    List<String> skills,
    Integer resumeScore
) {
}

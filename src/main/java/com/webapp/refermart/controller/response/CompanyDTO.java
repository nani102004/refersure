package com.webapp.refermart.controller.response;

import lombok.Builder;

import java.util.List;
@Builder
public record CompanyDTO(
    String companyId,
    String name,
    String logoUrl,
    String careerPageUrl,
    String description,
    List<String> benefits,
    String industryType,
    String size
) {}

package com.webapp.refermart.controller.response;

import java.util.List;

public record ReferrerOnboardingMetadataDTO(
    List<OptionDTO> disciplines,
    List<OptionDTO> countries
) {
}

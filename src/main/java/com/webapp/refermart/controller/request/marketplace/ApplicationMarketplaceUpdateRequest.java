package com.webapp.refermart.controller.request.marketplace;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApplicationMarketplaceUpdateRequest {
    @NotBlank
    String marketplaceListingId;
    @NotBlank
    String applicationId;
}

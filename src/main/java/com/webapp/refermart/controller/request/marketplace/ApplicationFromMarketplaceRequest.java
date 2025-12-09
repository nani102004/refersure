package com.webapp.refermart.controller.request.marketplace;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApplicationFromMarketplaceRequest {
    @NotBlank
    String marketplaceListingId;
}

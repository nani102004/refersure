package com.webapp.refermart.controller;

import com.webapp.refermart.context.UserContextProvider;
import com.webapp.refermart.controller.request.CreateMarketplaceRequest;
import com.webapp.refermart.controller.request.marketplace.ApplicationFromMarketplaceRequest;
import com.webapp.refermart.controller.request.marketplace.ApplicationMarketplaceUpdateRequest;
import com.webapp.refermart.controller.response.MarketplaceListing;
import com.webapp.refermart.service.MarketplaceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.webapp.refermart.constant.SecurityConstants.MARKETPLACE_ENDPOINT_PREFIX;

import java.util.List;

@RestController
@RequestMapping(MARKETPLACE_ENDPOINT_PREFIX)
public class MarketplaceController {
    private final MarketplaceService marketplaceService;


    @Autowired
    public MarketplaceController(MarketplaceService marketplaceService) {
        this.marketplaceService = marketplaceService;
    }

    @GetMapping("/listings")
    public List<MarketplaceListing> getMarketplaceListings() {
        return marketplaceService.getMarketplaceListings();
    }

    @PostMapping("/application/create")
    public ResponseEntity<Void> createApplicationFromMarketplace(@Valid @RequestBody final ApplicationFromMarketplaceRequest applicationFromMarketplaceRequest) {
        marketplaceService.createApplicationFromMarketplace(applicationFromMarketplaceRequest);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/application/update")
    public ResponseEntity<Void> updateApplicationAndMarketplace(@Valid @RequestBody final ApplicationMarketplaceUpdateRequest applicationMarketplaceUpdateRequest) {
        marketplaceService.updateApplicationAndMarketplace(applicationMarketplaceUpdateRequest);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/enroll")
    public ResponseEntity<Void> createMarketplace(@RequestBody @Valid CreateMarketplaceRequest createMarketplaceRequest) {
        final String userId = UserContextProvider.getUserIdOrException();
        marketplaceService.createMarketplace(createMarketplaceRequest, userId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/update-status/{marketplaceId}")
    public ResponseEntity<Void> updateMarketplaceListingStatus(@PathVariable String marketplaceId){
        marketplaceService.updateMarketPlaceListing(marketplaceId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<String>> getMarketplaceRegistrationsForUser() {
        String userId = UserContextProvider.getUserIdOrException();
        List<String> registrations = marketplaceService.getRegistrationsByUserId(userId);
        return ResponseEntity.ok(registrations);
    }

}

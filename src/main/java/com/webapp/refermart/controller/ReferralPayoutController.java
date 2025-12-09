package com.webapp.refermart.controller;

import com.webapp.refermart.configuration.AppConfig;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.model.UserRole;
import com.webapp.refermart.model.ddb.ReferralToken;
import com.webapp.refermart.service.ReferralPayoutService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

import static com.webapp.refermart.constant.SecurityConstants.PUBLIC_ENDPOINT_PREFIX;
import static com.webapp.refermart.constant.SecurityConstants.REFERRER_PAYOUT_ENDPOINT;

@RestController
@RequestMapping
public class ReferralPayoutController {

    private final ReferralPayoutService referralPayoutService;
    private final AppConfig appConfig;

    public ReferralPayoutController(ReferralPayoutService referralPayoutService, AppConfig appConfig) {
        this.referralPayoutService = referralPayoutService;
        this.appConfig = appConfig;
    }

    @PostMapping(REFERRER_PAYOUT_ENDPOINT + "/request")
    public ResponseEntity<String> requestPayout() {
        referralPayoutService.referralUserValidation();
        referralPayoutService.sendReferralPayoutNotification();
        return ResponseEntity.ok().build();
    }

    @GetMapping(PUBLIC_ENDPOINT_PREFIX + "/referraltoken")
    public void handleReferralSignup(
            @RequestParam("token") String token,
            HttpServletResponse response
    ) throws IOException {
        ReferralToken referralToken = referralPayoutService.getReferralTokenOrException(token);
        referralPayoutService.referralTokenValidation(referralToken);

        response.addCookie(referralPayoutService.createReferralTokenCookie(token));
        response.addCookie(referralPayoutService.createRoleInCookie(UserRole.REFERRER));
        response.sendRedirect(appConfig.getWebURL() + "/auth");
        return;
    }
}

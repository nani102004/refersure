package com.webapp.refermart.controller;

import com.webapp.refermart.configuration.AppConfig;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.model.UserRole;
import com.webapp.refermart.model.ddb.ReferralToken;
import com.webapp.refermart.service.ReferralPayoutService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.io.IOException;
import static com.webapp.refermart.constant.SecurityConstants.PUBLIC_ENDPOINT_PREFIX;

@RestController
@RequestMapping(PUBLIC_ENDPOINT_PREFIX)
public class ReferralPayoutPublicController {

    private final ReferralPayoutService referralPayoutService;
    private final AppConfig appConfig;

    public ReferralPayoutPublicController(ReferralPayoutService referralPayoutService, AppConfig appConfig) {
        this.referralPayoutService = referralPayoutService;
        this.appConfig = appConfig;
    }

    @GetMapping("/referraltoken")
    public ResponseEntity<String> handleReferralSignup(
            @RequestParam("token") String token,
            HttpServletResponse response
    ) throws IOException {
        try {
            ReferralToken referralToken = referralPayoutService.getReferralTokenOrException(token);
            referralPayoutService.referralTokenValidation(referralToken);
        } catch (final InvalidInputException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
        response.addCookie(referralPayoutService.createReferralTokenCookie(token));
        response.addCookie(referralPayoutService.createRoleInCookie(UserRole.REFERRER));
        response.sendRedirect(appConfig.getWebURL() + "/auth");
        return null;
    }
}

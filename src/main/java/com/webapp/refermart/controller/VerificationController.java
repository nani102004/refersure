package com.webapp.refermart.controller;

import com.webapp.refermart.controller.request.ReferralVerificationRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.google.api.client.util.Value;
import com.webapp.refermart.constant.ParameterStoreKeys;
import com.webapp.refermart.context.UserContextProvider;
import com.webapp.refermart.service.ParameterStoreService;
import com.webapp.refermart.service.VerificationService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

import static com.webapp.refermart.constant.SecurityConstants.VERIFICATION_ENDPOINT_PREFIX;

@RestController
@RequestMapping(VERIFICATION_ENDPOINT_PREFIX)
public class VerificationController {
    
    private final VerificationService verificationService ;

    @Autowired
    private ParameterStoreService parameterStoreService;


    public VerificationController(VerificationService verificationService) {this.verificationService = verificationService;}
    
    @PostMapping("/complete")
    public ResponseEntity<Void> completeReferral(@RequestParam String applicationId, @RequestParam String referrerId) {
        verificationService.createVerification(applicationId, referrerId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/verify")
    public ResponseEntity<Void> verifyReferral(@RequestParam String token) {
    String jwtSecret = parameterStoreService.getParameterValue(ParameterStoreKeys.JWT_SECRET_KEY.getKey());
    Claims claims = Jwts.parser()
            .setSigningKey(jwtSecret.getBytes())
            .parseClaimsJws(token)
            .getBody();

    String applicationId = claims.get("applicationId", String.class);
    boolean isVerified = "YES".equals(claims.get("response", String.class));

    verificationService.handleVerificationResponse(applicationId, isVerified);
    return ResponseEntity.ok().build();
}

    @PostMapping("/referral")
    public ResponseEntity<Void> referralVerification(@RequestBody ReferralVerificationRequest referralVerificationRequest) {
        verificationService.handleVerificationEvent(referralVerificationRequest);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/referral/retry")
    public ResponseEntity<Void> referralVerificationRetry(@RequestBody ReferralVerificationRequest referralVerificationRequest) {
        verificationService.handleRetryEvent(referralVerificationRequest);
        return ResponseEntity.ok().build();
    }

}

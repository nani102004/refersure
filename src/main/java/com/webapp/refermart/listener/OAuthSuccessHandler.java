package com.webapp.refermart.listener;

import com.webapp.refermart.configuration.AppConfig;
import com.webapp.refermart.model.ddb.UserProfile;
import com.webapp.refermart.model.UserRole;
import com.webapp.refermart.service.AuthenticationService;
import com.webapp.refermart.service.ReferralPayoutService;
import com.webapp.refermart.service.UserProfileService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.atomic.AtomicReference;

import static com.webapp.refermart.constant.CookieConstants.ROLE_COOKIE_NAME;
import static com.webapp.refermart.constant.CookieConstants.REFERRAL_TOKEN_COOKIE_NAME;
import static com.webapp.refermart.constant.EndpointConstants.FORWARD_SLASH;
import static com.webapp.refermart.constant.OAuthConstants.SCOPE_EMAIL;
import static com.webapp.refermart.util.CookieUtil.getCookieValueFromRequest;

@Slf4j
@Component
public class OAuthSuccessHandler implements AuthenticationSuccessHandler {

    private final AuthenticationService authenticationService;
    private final UserProfileService userProfileService;
    private final AppConfig appConfig;
    private final ReferralPayoutService referralPayoutService;

    @Autowired
    public OAuthSuccessHandler(final AuthenticationService authenticationService,
                               final UserProfileService userProfileService,
                               final AppConfig appConfig,
                               final ReferralPayoutService referralPayoutService) {
        this.authenticationService = authenticationService;
        this.userProfileService = userProfileService;
        this.appConfig = appConfig;
        this.referralPayoutService = referralPayoutService;
    }

    @Override
    public void onAuthenticationSuccess(final HttpServletRequest request,
                                        final HttpServletResponse response,
                                        final Authentication authentication) throws IOException {

        final OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        final UserRole stateRole = getRoleFromCookie(request);
        final String referralToken = getReferralTokenFromCookie(request);

        final String emailId = oauthToken.getPrincipal().getAttribute(SCOPE_EMAIL);

        final AtomicReference<Boolean> newUser = new AtomicReference<>(false);
        final UserProfile userProfile = getOrCreateUserProfile(emailId, newUser, oauthToken);

        if(stateRole != null && stateRole.equals(UserRole.REFERRER) && referralToken != null){
            referralPayoutService.updateTokenAsUsed(referralToken);
            Cookie referralTokenCookie = referralPayoutService.deleteReferralTokenCookie(referralToken);
            Cookie roleCookie = referralPayoutService.deleteRoleInCookie(stateRole);

            response.addCookie(roleCookie);
            response.addCookie(referralTokenCookie);
        }

        Instant now = Instant.now();
        if(userProfile.getUserRoles() != null && userProfile.getUserRoles().contains(UserRole.CANDIDATE) && isFirstLoginOfMonth(userProfile.getLastLoginAt(), now)) {
            final Integer DEFAULT_QUOTA = appConfig.getMaxMarketPlaceQuota();
            Integer currentQuota = userProfile.getMarketplaceQuota();
            if (currentQuota == null || currentQuota <= DEFAULT_QUOTA) {
                userProfile.setMarketplaceQuota(DEFAULT_QUOTA);
            }
        }
        userProfile.setLastLoginAt(now);
        userProfileService.updateUserProfile(userProfile);

        response.addCookie(authenticationService.createAccessTokenCookie(userProfile));
        response.addCookie(authenticationService.createRefreshTokenCookieAndSaveInRepository(userProfile));
        sendRedirectBasedOnUserAndRole(response, newUser, stateRole, userProfile);
    }

    private void sendRedirectBasedOnUserAndRole(final HttpServletResponse response,
                                                final AtomicReference<Boolean> newUser,
                                                final UserRole stateRole,
                                                final UserProfile userProfile) throws IOException {

        final String webURL = appConfig.getWebURL();

        if (stateRole == null && (userProfile.getUserRoles() == null || userProfile.getUserRoles().isEmpty())) {
            response.sendRedirect(webURL + "/onboarding");
            return;
        }

        if (stateRole != null) {
            boolean hasRole = userProfileService.userHasRole(userProfile, stateRole);

            if (newUser.get() || !hasRole) {
                response.sendRedirect(webURL + "/onboarding" + generateRolePath(stateRole));
            } else {
                response.sendRedirect(webURL + generateRolePath(stateRole));
            }
            return;
        }

        response.sendRedirect(webURL + generateRolePath(userProfile.getUserRoles().iterator().next()));
    }

    private boolean isFirstLoginOfMonth(Instant lastLoginAt, Instant now) {
        if (lastLoginAt == null) {
            return true;
        }

        ZonedDateTime lastLogin = lastLoginAt.atZone(ZoneId.systemDefault());
        ZonedDateTime current = now.atZone(ZoneId.systemDefault());

        return lastLogin.getMonth() != current.getMonth() || lastLogin.getYear() != current.getYear();
    }

    private UserProfile getOrCreateUserProfile(final String emailId,
                                               final AtomicReference<Boolean> newUser,
                                               final OAuth2AuthenticationToken oauthToken) {
        return userProfileService.getUserProfileFromEmail(emailId)
                .orElseGet(() -> {
                    newUser.set(true);
                    userProfileService.createMinimalUserProfile(emailId, oauthToken);
                    return userProfileService.getUserProfileFromEmail(emailId).orElseThrow(
                            () -> new IllegalStateException("Failed to create profile for new user with email " + emailId)
                    );
                });
    }

    private UserRole getRoleFromCookie(final HttpServletRequest request) {
        final String role = getCookieValueFromRequest(request, ROLE_COOKIE_NAME);
        return EnumUtils.getEnum(UserRole.class, role);
    }

    private String getReferralTokenFromCookie(final HttpServletRequest request) {
        return getCookieValueFromRequest(request, REFERRAL_TOKEN_COOKIE_NAME);
    }

    private String generateRolePath(final UserRole userRole) {
        return FORWARD_SLASH + userRole.name().toLowerCase();
    }

}
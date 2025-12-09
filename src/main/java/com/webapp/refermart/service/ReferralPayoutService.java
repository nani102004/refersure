package com.webapp.refermart.service;

import com.webapp.refermart.configuration.AppConfig;
import com.webapp.refermart.context.UserContextProvider;
import com.webapp.refermart.dao.ReferralTokenDAO;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.model.UserRole;
import com.webapp.refermart.model.ddb.ReferralToken;
import com.webapp.refermart.model.ddb.UserProfile;
import jakarta.servlet.http.Cookie;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.webapp.refermart.constant.CookieConstants.REFERRAL_TOKEN_COOKIE_NAME;
import static com.webapp.refermart.constant.CookieConstants.ROLE_COOKIE_NAME;
import static com.webapp.refermart.constant.EndpointConstants.FORWARD_SLASH;
import static com.webapp.refermart.template.EmailTemplate.REFERRAL_PAYOUT_EMAIL_TEMPLATE;

@Service
public class ReferralPayoutService {
    private final UserProfileService userProfileService;
    private final EmailService emailService;
    private final AppConfig appConfig;
    private final ReferralTokenDAO referralTokenDAO;

    public ReferralPayoutService(UserProfileService userProfileService,
                                 EmailService emailService,
                                 AppConfig appConfig,
                                 ReferralTokenDAO referralTokenDAO) {
        this.userProfileService = userProfileService;
        this.emailService = emailService;
        this.appConfig = appConfig;
        this.referralTokenDAO = referralTokenDAO;
    }

    public void updateTokenAsUsed(String token) {

        ReferralToken referralToken = getReferralTokenOrException(token);
        referralToken = referralToken.toBuilder()
                .redeemedAt(System.currentTimeMillis())
                .redeemed(true)
                .build();

        referralTokenDAO.update(referralToken);
    }

    public Cookie createRoleInCookie(final UserRole role) {
        final Cookie roleCookie = new Cookie(ROLE_COOKIE_NAME, role.toString());
        roleCookie.setHttpOnly(true);
//        roleCookie.setSecure(true);
        roleCookie.setPath(FORWARD_SLASH);
        roleCookie.setMaxAge((int) TimeUnit.HOURS.toSeconds(1));
        return roleCookie;
    }

    public Cookie deleteRoleInCookie(final UserRole role) {
        final Cookie roleCookie = new Cookie(ROLE_COOKIE_NAME, role.toString());
        roleCookie.setHttpOnly(true);
//        roleCookie.setSecure(true);
        roleCookie.setPath(FORWARD_SLASH);
        roleCookie.setMaxAge(0);
        return roleCookie;
    }

    public Cookie createReferralTokenCookie(final String token) {
        final Cookie referralTokenCookie = new Cookie(REFERRAL_TOKEN_COOKIE_NAME, token);
        referralTokenCookie.setHttpOnly(true);
//        accessTokenCookie.setSecure(true);
        referralTokenCookie.setPath(FORWARD_SLASH);
        referralTokenCookie.setMaxAge((int) TimeUnit.HOURS.toSeconds(1));
        return referralTokenCookie;
    }

    public Cookie deleteReferralTokenCookie(final String token) {
        final Cookie referralTokenCookie = new Cookie(REFERRAL_TOKEN_COOKIE_NAME, token);
        referralTokenCookie.setHttpOnly(true);
//        accessTokenCookie.setSecure(true);
        referralTokenCookie.setPath(FORWARD_SLASH);
        referralTokenCookie.setMaxAge((int) 0);
        return referralTokenCookie;
    }

    public void referralTokenValidation(ReferralToken referralToken) {
        Instant now = Instant.now();
        if (referralToken.getRedeemed()) {
            throw new InvalidInputException("Token is already redeemed", "token already redeemed");
        } else if (now.getEpochSecond() > referralToken.getOfferValidTill()) {
            throw new InvalidInputException("Token is expired", "token expired");
        }
    }

    public void referralUserValidation() {
        String userId = UserContextProvider.getUserIdOrException();
        List<ReferralToken> referralTokenList = referralTokenDAO.getAllFromIndex(userId, "referrerId-index");
        if (!referralTokenList.isEmpty() && isHasUnredeemed(referralTokenList)) {
            throw new InvalidInputException(
                    "mail already sent to :" + referralTokenList.get(0).getEmail()  +"." + " Please check your mail"
            );
        }
    }

    private static boolean isHasUnredeemed(List<ReferralToken> referralTokenList) {
        return referralTokenList.stream()
                .anyMatch(token -> Boolean.FALSE.equals(token.getRedeemed()));
    }

    public ReferralToken getReferralTokenOrException(final String token) {
        return getReferralToken(token)
                .orElseThrow(() ->
                        new InvalidInputException("No referral token found for userId - " + token, "token not found"));
    }

    public Optional<ReferralToken> getReferralToken(final String token) {
        return referralTokenDAO.fetch(token);
    }

    public void sendReferralPayoutNotification() {
        String userId = UserContextProvider.getUserIdOrException();
        try {
            UserProfile userProfile = userProfileService.getUserProfileOrException(userId);
            String toEmail = userProfile.getEmailId();
            String referrerName = userProfile.getName();

            String fromEmail = appConfig.getSenderEmail();
            UserRole userRole = UserRole.REFERRER;
            String baseUrl = appConfig.getWebURL();
            String token = UUID.randomUUID().toString();

            String referralUrl = baseUrl +"/api/v1/public" + "/referraltoken?token=" + token;

            ReferralToken referralToken = ReferralToken.builder()
                    .token(token)
                    .referrerId(userId)
                    .role(userRole)
                    .email(toEmail)
                    .createdAt(System.currentTimeMillis())
                    .redeemed(false)
                    .offerValidTill(Instant.now().getEpochSecond() + 60*60*24*5)
                    .build();

            referralTokenDAO.create(referralToken);
            sendReferralPayoutEmail(toEmail, fromEmail, referralUrl,referrerName);
        } catch (Exception e) {
            throw new ServiceException("Error occurred while sending referral payout notification for user: " + userId, e, "Failed to send referral email");
        }
    }

    private void sendReferralPayoutEmail(String toEmail, String fromEmail,String referralUrl,String referrerName) {
        final String subject = REFERRAL_PAYOUT_EMAIL_TEMPLATE.getSubject();
        final String bodyText = String.format(
                REFERRAL_PAYOUT_EMAIL_TEMPLATE.getBodyText(),
                referrerName, referralUrl
        );
        final String bodyHtml = String.format(
                REFERRAL_PAYOUT_EMAIL_TEMPLATE.getBodyHtml(),
                referrerName, referralUrl,referralUrl
        );

        emailService.sendEmail(
                toEmail,
                fromEmail,
                subject,
                bodyText,
                bodyHtml,
                REFERRAL_PAYOUT_EMAIL_TEMPLATE.getTags()
        );
    }
}

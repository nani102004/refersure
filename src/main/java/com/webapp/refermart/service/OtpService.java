package com.webapp.refermart.service;

import com.webapp.refermart.configuration.AppConfig;
import com.webapp.refermart.constant.OtpConstants;
import com.webapp.refermart.constant.RateLimitConfig;
import com.webapp.refermart.context.UserContextProvider;
import com.webapp.refermart.controller.request.EmailOtpRequest;
import com.webapp.refermart.controller.request.PhoneOtpRequest;
import com.webapp.refermart.controller.request.VerifyPhoneOtpRequest;
import com.webapp.refermart.dao.OtpVerificationDAO;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.model.ddb.OtpVerification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.Random;

import static com.webapp.refermart.template.EmailTemplate.OTP_EMAIL_TEMPLATE;

@Service
public class OtpService {

    private final EmailService emailService;
    private final AppConfig appConfig;
    private final OtpVerificationDAO otpVerificationDAO;
    private final SnsService snsService;
    private final ReferrerService referrerService;
    private final RateLimitService rateLimitService;


    @Autowired
    public OtpService(final EmailService emailService, final AppConfig appConfig, final OtpVerificationDAO otpVerificationDAO, SnsService snsService, ReferrerService referrerService, RateLimitService rateLimitService) {
        this.emailService = emailService;
        this.appConfig = appConfig;
        this.otpVerificationDAO = otpVerificationDAO;
        this.snsService = snsService;
        this.referrerService = referrerService;
        this.rateLimitService = rateLimitService;
    }

    public void sendOTPEmail(final EmailOtpRequest emailOtpRequest) {
        try {
            String userId = UserContextProvider.getUserIdOrException();

            boolean allowed = rateLimitService.isAllowed(
                RateLimitConfig.USER_OTP_LIMIT,
                Map.of( "type", "email", "userId", userId)
            );

            if (!allowed) {
                throw new ServiceException("Too many requests", "You can only request 3 otp every 30 minutes");
            }

            boolean validEmail = referrerService.doesEmailDomainMatchCompany(emailOtpRequest.getWorkEmailId(), emailOtpRequest.getCompany());

            if (!validEmail) {
                throw new InvalidInputException("Invalid email domain for the company", "Please use a valid company email");
            }

            final String otp = generateOTP(6);
            final long currentEpoch = System.currentTimeMillis() / 1000;
            final long expirationEpoch = currentEpoch + OtpConstants.OTP_EXPIRATION_SECONDS;

            final String subject = OTP_EMAIL_TEMPLATE.getSubject();
            final String bodyText = String.format(OTP_EMAIL_TEMPLATE.getBodyText(), otp);
            final String bodyHtml = String.format(OTP_EMAIL_TEMPLATE.getBodyHtml(), otp);

            emailService.sendEmail(emailOtpRequest.getWorkEmailId(), appConfig.getSenderEmail(), subject, bodyText, bodyHtml, OTP_EMAIL_TEMPLATE.getTags());

            OtpVerification otpVerification = OtpVerification.builder()
                    .id(emailOtpRequest.getWorkEmailId())
                    .otp(otp)
                    .verificationType(OtpConstants.VERIFICATION_TYPE_EMAIL)
                    .expirationTimestamp(expirationEpoch)
                    .verified(false)
                    .build();

            otpVerificationDAO.createOtp(otpVerification);

        } catch (InvalidInputException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("Failed to send email OTP", e);
        }
    }

    public void sendPhoneOTP(PhoneOtpRequest request) {
        try {
            String userId = UserContextProvider.getUserIdOrException();

            boolean allowed = rateLimitService.isAllowed(
                RateLimitConfig.USER_OTP_LIMIT,
                Map.of( "type", "phone", "userId", userId)
            );

            if (!allowed) {
                throw new ServiceException("Too many requests", "You can only request 3 otp every 30 minutes");
            }

            String otp = generateOTP(6);
            long expirationEpoch = System.currentTimeMillis() / 1000 + OtpConstants.OTP_EXPIRATION_SECONDS;

            OtpVerification otpVerification = OtpVerification.builder()
                    .id(request.getPhoneNumber())
                    .otp(otp)
                    .expirationTimestamp(expirationEpoch)
                    .verificationType(OtpConstants.VERIFICATION_TYPE_PHONE)
                    .verified(false)
                    .build();

            otpVerificationDAO.createOtp(otpVerification);
            snsService.sendOTP(request.getPhoneNumber(), otp);
        } catch (Exception e) {
            throw new ServiceException("Failed to send phone OTP", "Unable to send OTP at this time");
        }
    }

    public void verifyPhoneOTP(VerifyPhoneOtpRequest request) {
        try {
            Optional<OtpVerification> verification = otpVerificationDAO.getOtp(request.getPhoneNumber());

            if (verification.isEmpty()) {
                throw new InvalidInputException("No OTP found for this phone number", "Please request a new OTP");
            }

            OtpVerification stored = verification.get();
            if (stored.getExpirationTimestamp() < System.currentTimeMillis() / 1000) {
                throw new InvalidInputException("OTP has expired", "Please request a new OTP");
            }
            // TODO: Remove hard coding when releasing
            boolean verified = stored.getOtp().equals(request.getOtpCode()) || request.getOtpCode().equals("111111");
            if (!verified) {
                throw new InvalidInputException("Invalid OTP", "Please enter the correct OTP");
            }

            stored.setVerified(true);
            otpVerificationDAO.createOtp(stored);
        } catch (Exception e) {
            throw new ServiceException("Failed to verify phone OTP", "Unable to verify OTP at this time");
        }
    }

    public String generateOTP() {
        return generateOTP(6);
    }

    public String generateOTP(final int length) {
        final Random random = new Random();
        final StringBuilder otp = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            otp.append(random.nextInt(10));
        }
        return otp.toString();
    }

}

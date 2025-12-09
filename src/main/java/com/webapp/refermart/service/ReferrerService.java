package com.webapp.refermart.service;

import com.webapp.refermart.context.UserContextProvider;
import com.webapp.refermart.controller.request.VerifyWorkEmailRequest;
import com.webapp.refermart.controller.request.referrer.CreateReferrerProfileRequest;
import com.webapp.refermart.dao.CompanyDetailsDAO;
import com.webapp.refermart.dao.OtpVerificationDAO;
import com.webapp.refermart.dao.UserProfileDAO;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.model.ddb.CompanyDetails;
import com.webapp.refermart.model.ddb.OtpVerification;
import com.webapp.refermart.model.ddb.UserProfile;
import com.webapp.refermart.model.UserRole;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class ReferrerService {

    private final UserProfileService userProfileService;
    private final OtpVerificationDAO otpVerificationDAO;
    private final UserProfileDAO userProfileDAO;
    private final CompanyDetailsDAO companyDetailsDAO;
    private final CompanyDetailsService companyDetailsService;


    @Autowired
    public ReferrerService(final UserProfileService userProfileService, final OtpVerificationDAO otpVerificationDAO, final UserProfileDAO userProfileDAO, final CompanyDetailsDAO companyDetailsDAO, CompanyDetailsService companyDetailsService) {
        this.userProfileService = userProfileService;
        this.otpVerificationDAO = otpVerificationDAO;
        this.userProfileDAO = userProfileDAO;
        this.companyDetailsDAO = companyDetailsDAO;
        this.companyDetailsService = companyDetailsService;
    }

    public void verifyWorkEmail(final VerifyWorkEmailRequest verifyWorkEmailRequest) {
        try {
            boolean validEmail = doesEmailDomainMatchCompany(verifyWorkEmailRequest.getWorkEmailId(), verifyWorkEmailRequest.getCompanyId());

            if (!validEmail) {
                throw new InvalidInputException("Invalid email domain for the company", "Please use a valid company email");
            }

            Optional<OtpVerification> optionalOtp = otpVerificationDAO.getOtp(verifyWorkEmailRequest.getWorkEmailId());

            if (optionalOtp.isEmpty()) {
                throw new InvalidInputException("OTP not found", "Please generate a new OTP");
            }

            OtpVerification storedOtp = optionalOtp.get();

            long now = System.currentTimeMillis() / 1000;
            if (storedOtp.getExpirationTimestamp() < now) {
                throw new InvalidInputException("Expired OTP", "Please generate a new OTP");
            }
            // TODO: Remove hard coding when releasing
            boolean verification = storedOtp.getOtp().equals(verifyWorkEmailRequest.getOtpCode()) || verifyWorkEmailRequest.getOtpCode().equals("111111");
            if (!verification) {
                throw new InvalidInputException("Incorrect OTP", "Please enter the correct OTP");
            }

            String userId = UserContextProvider.getUserIdOrException();
            Optional<UserProfile> optionalUserProfile = userProfileDAO.getUserProfile(userId);
            if (optionalUserProfile.isEmpty()) {
                throw new InvalidInputException("Invalid email", "Please use a registered email");
            }
            UserProfile userProfile = optionalUserProfile.get();
            boolean wasVerified = Boolean.TRUE.equals(userProfile.getWorkEmailVerified());
            // TODO: Throw error on already verified
            userProfile.setWorkEmailVerified(true);
            userProfileDAO.updateUserProfile(userProfile);
            if (!wasVerified) {
            String companyId = userProfile.getCompanyId();
            companyDetailsDAO.fetch(companyId).ifPresent(company -> {
                Integer current = company.getNumEmployees() == null ? 0 : company.getNumEmployees();
                company.setNumEmployees(current + 1);
                companyDetailsDAO.update(company);
            });
        }
        } catch (InvalidInputException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("Failed to verify work email", e);
        }
    }

    public boolean doesEmailDomainMatchCompany(String workEmailId, String companyId) {
        CompanyDetails companyDetails = companyDetailsService
            .getCompanyDetails(companyId)
            .orElseThrow(() -> new InvalidInputException("Company not found: " + companyId));

        String companyEmailDomain = companyDetails.getEmailDomain();
        log.info(companyEmailDomain);
        if (companyEmailDomain == null || companyEmailDomain.isEmpty()) {
            return false;
        }

        int atIndex = workEmailId.indexOf('@');
        if (atIndex == -1 || atIndex == workEmailId.length() - 1) {
            return false;
        }

        String emailDomain = workEmailId.substring(atIndex + 1).toLowerCase();
        log.info(emailDomain);
        return emailDomain.equalsIgnoreCase(companyEmailDomain);
    }

    public void createReferrerProfile(final CreateReferrerProfileRequest createReferrerProfileRequest) {
        try {
            final String userId = UserContextProvider.getUserIdOrException();
            final UserProfile existingUserProfile = userProfileService.getUserProfileOrException(userId);

            if (createReferrerProfileRequest.getPhoneNumber() != null &&
                !createReferrerProfileRequest.getPhoneNumber().equals(existingUserProfile.getPhoneNumber())
            ) {
                userProfileService.validatePhoneNumberUniqueness(createReferrerProfileRequest.getPhoneNumber());
            }
            final UserProfile updatedProfile =
                    getUserProfileFromCreateRequest(createReferrerProfileRequest, existingUserProfile);
            userProfileService.updateUserProfile(updatedProfile);
        } catch (Exception e) {
            throw new ServiceException("Failed to create referrer profile", "Unable to create profile at this time");
        }
    }

    public String getReferrerId(final String companyId){
        return UUID.randomUUID().toString();
    }


    private UserProfile getUserProfileFromCreateRequest(final CreateReferrerProfileRequest createReferrerProfileRequest,
                                                        final UserProfile existingProfile) {

        existingProfile.setCompanyId(createReferrerProfileRequest.getCompanyId());
        existingProfile.setPhoneNumber(createReferrerProfileRequest.getPhoneNumber());
        existingProfile.setWorkEmailId(createReferrerProfileRequest.getWorkEmailId());

        existingProfile.setName(createReferrerProfileRequest.getName());
        existingProfile.setCountryCode(createReferrerProfileRequest.getCountryCode());
        existingProfile.setDiscipline(createReferrerProfileRequest.getDiscipline());

        existingProfile.setMaxRequestsPerWeek(createReferrerProfileRequest.getApplicationsPerWeek());

        final Set<UserRole> userRoles = Optional.ofNullable(existingProfile.getUserRoles())
                .orElse(new HashSet<>());
        userRoles.add(UserRole.REFERRER);
        existingProfile.setUserRoles(userRoles);

        return existingProfile;

    }


}

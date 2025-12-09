package com.webapp.refermart.service;

import com.webapp.refermart.configuration.AppConfig;
import com.webapp.refermart.context.UserContextProvider;
import com.webapp.refermart.controller.request.candidate.CreateCandidateRequest;
import com.webapp.refermart.controller.request.candidate.UpdateCandidateRequest;
import com.webapp.refermart.controller.request.userprofile.CreateUserProfileRequest;
import com.webapp.refermart.controller.request.userprofile.UpdateUserProfileRequest;
import com.webapp.refermart.controller.response.UserDTO;
import com.webapp.refermart.dao.UserProfileDAO;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.model.RiskLevel;
import com.webapp.refermart.model.UserRole;
import com.webapp.refermart.model.ddb.Resume;
import com.webapp.refermart.model.ddb.UserProfile;
import com.webapp.refermart.util.AppCollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.context.event.EventListener;
import com.webapp.refermart.event.ResumeUpdatedEvent;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class UserProfileService {

    private final UserProfileDAO userProfileDAO;
    private final ResumeService resumeService;
    private final AppConfig appConfig;
    private final SubscriptionService subscriptionService;

    @Autowired
    public UserProfileService(final UserProfileDAO userProfileDAO,
                              final ResumeService resumeService,
                              final AppConfig appConfig,
                              final SubscriptionService subscriptionService
    ) {
        this.userProfileDAO = userProfileDAO;
        this.resumeService = resumeService;
        this.appConfig = appConfig;
        this.subscriptionService = subscriptionService;
    }

    public void createUserProfile(final CreateUserProfileRequest createUserProfileRequest) {
        final UserProfile userProfile = createUserProfileFromRequest(createUserProfileRequest);
        userProfileDAO.createUserProfile(userProfile);
    }

    public void createMinimalUserProfile(final String emailId, final OAuth2AuthenticationToken oauthToken) {
        String givenName = oauthToken.getPrincipal().getAttribute("given_name");
        String familyName = oauthToken.getPrincipal().getAttribute("family_name");
        String name = oauthToken.getPrincipal().getAttribute("name");
        Boolean emailVerified = oauthToken.getPrincipal().getAttribute("email_verified");
        Map<String, String> oauthAttributes = new HashMap<>();
        if (givenName != null) oauthAttributes.put("given_name", givenName);
        if (familyName != null) oauthAttributes.put("family_name", familyName);
        if (name != null) oauthAttributes.put("name", name);
        if (emailVerified != null) oauthAttributes.put("email_verified", emailVerified.toString());

        final UserProfile minimalUserProfile = UserProfile.builder()
                .userId(generateNewUserId())
                .oauthAttributes(oauthAttributes)
                .emailId(emailId)
                .build();

        userProfileDAO.createUserProfile(minimalUserProfile);
    }

    public Optional<UserProfile> getUserProfile(final String userId) {
        return userProfileDAO.getUserProfile(userId);
    }

    public Optional<UserDTO> getUserProfileDTO(final String userId) {
        return userProfileDAO.getUserProfile(userId).map(profile -> {
            String resumeId = profile.getResumeId();
            AtomicReference<String> resumeUrlRef = new AtomicReference<>(null);

            if (resumeId != null && !resumeId.isEmpty()) {
                resumeService.getResume(resumeId).ifPresent(resume -> {
                    try {
                        String resolved = new URI(appConfig.getResumeS3URL())
                            .resolve(resume.getResumeFileKey())
                            .toString();
                        resumeUrlRef.set(resolved);
                    } catch (URISyntaxException ignored) {}
                });
            }


            return UserDTO.builder()
                .userId(profile.getUserId())
                .emailId(profile.getEmailId())
                .name(profile.getName())
                .discipline(profile.getDiscipline())
                .countryCode(profile.getCountryCode())
                .userRoles(profile.getUserRoles())
                .phoneNumber(profile.getPhoneNumber())
                .companyId(profile.getCompanyId())
                .workEmailId(profile.getWorkEmailId())
                .workEmailVerified(profile.getWorkEmailVerified())
                .maxRequestsPerWeek(profile.getMaxRequestsPerWeek())
                .linkedInUrl(profile.getLinkedInUrl())
                .resumeId(profile.getResumeId())
                .resumeUrl(resumeUrlRef.get())
                .marketplaceQuota(profile.getMarketplaceQuota())
                .writeUp(profile.getWriteUp())
                .lastLoginAt(profile.getLastLoginAt())
                .referralQuota(profile.getReferralQuota())
                .boostQuota(profile.getBoostQuota())
                .build();
        });
    }


    public UserProfile getUserProfileOrException(final String userId) {
        return getUserProfile(userId)
                .orElseThrow(() ->
                        new InvalidInputException("No user profile found for userId - " + userId, "User not found"));
    }

    public Optional<UserProfile> getUserProfileFromEmail(final String emailId) {
        return userProfileDAO.getUserProfileFromEmail(emailId);
    }

    public void updateUserProfile(final String userId,
                                  final UpdateUserProfileRequest updateUserProfileRequest) {
        final UserProfile existingUserProfile = getUserProfile(userId)
                .orElseThrow(() ->
                        new InvalidInputException("No user profile found for userId - " + userId, "User not found"));
        final UserProfile updatedUserProfile = createUpdatedUserProfile(existingUserProfile, updateUserProfileRequest);
        userProfileDAO.updateUserProfile(updatedUserProfile);
    }

    public void updateUserProfile(final UserProfile userProfile) {
        userProfileDAO.updateUserProfile(userProfile);
    }

    public void deleteUserProfile(final String userId) {
        userProfileDAO.deleteUserProfile(userId);
    }

    public static UserProfile createUserProfileFromRequest(final CreateUserProfileRequest request) {
        return UserProfile.builder()
                .userId(request.getUserId())
                .emailId(request.getEmailId())
                .name(request.getName())
                .discipline(request.getDiscipline())
                .countryCode(request.getCountryCode())
                .userRoles(request.getUserRoles())
                .build();
    }

    public static UserProfile createUpdatedUserProfile(final UserProfile existingUserProfile,
                                                       final UpdateUserProfileRequest request) {

        final Set<UserRole> userRoles = Optional.ofNullable(
            AppCollectionUtils.mergeSets(existingUserProfile.getUserRoles(), request.getUserRoles()))
            .filter(roles -> !CollectionUtils.isEmpty(roles))
            .orElse(null);

            UserProfile.UserProfileBuilder builder = UserProfile.builder()
            .userId(existingUserProfile.getUserId())
            .emailId(request.getEmailId())
            .name(request.getName())
            .discipline(request.getDiscipline())
            .countryCode(request.getCountryCode())
            .userRoles(userRoles)
            .version(existingUserProfile.getVersion());

                if (request.getMaxRequestsPerWeek() != null) {
        builder.maxRequestsPerWeek(request.getMaxRequestsPerWeek());
    } else {
        builder.maxRequestsPerWeek(existingUserProfile.getMaxRequestsPerWeek());
    }

    return builder.build();
    }


    public UserProfile updateCandidateProfile(String userId, UpdateCandidateRequest request) {
        UserProfile existingProfile = getUserProfileOrException(userId);
        if (!userHasRole(existingProfile, UserRole.CANDIDATE)) {
            throw new InvalidInputException("User is not a candidate");
        }

        String resumeId = existingProfile.getResumeId();
        String newFileKey = request.getResumeFileKey();

        if (newFileKey != null && !newFileKey.isEmpty()) {
            Optional<Resume> existingResume = resumeService.getResume(resumeId);
            if (existingResume.isEmpty() || !newFileKey.equals(existingResume.get().getResumeFileKey())) {
                Resume newResume = resumeService.create(userId, newFileKey);
                resumeId = newResume.getResumeId();
            }
        }

        UserProfile updatedProfile = UserProfile.builder()
                .userId(existingProfile.getUserId())
                .emailId(existingProfile.getEmailId())
                .name(request.getName())
                .resumeId(resumeId)
                .linkedInUrl(request.getLinkedInUrl() != null ? request.getLinkedInUrl() : existingProfile.getLinkedInUrl())
                .phoneNumber(request.getPhoneNumber() != null ? request.getPhoneNumber() : existingProfile.getPhoneNumber())
                .userRoles(existingProfile.getUserRoles())
                .version(existingProfile.getVersion())
                .build();
        
        userProfileDAO.updateUserProfile(updatedProfile);
        return updatedProfile;
    }

    public void validatePhoneNumberUniqueness(String phoneNumber) {
        userProfileDAO.getUserProfileFromPhoneNumber(phoneNumber)
            .ifPresent(existing -> {
                throw new InvalidInputException(
                    "Phone number already associated with another user.",
                    "Phone number already associated with another user."
                );
            });
    }

    public void createCandidateProfile(CreateCandidateRequest request) {
        final String userId = UserContextProvider.getUserIdOrException();
        final UserProfile candidateProfile = getUserProfileOrException(userId);

        if (!request.getPhoneNumber().equals(candidateProfile.getPhoneNumber())) {
            validatePhoneNumberUniqueness(request.getPhoneNumber());
        }

        Resume resume = resumeService.create(candidateProfile.getUserId(), request.getResumeFileKey());

        candidateProfile.setName(request.getName());
        candidateProfile.setResumeId(resume.getResumeId());
        candidateProfile.setLinkedInUrl(request.getLinkedInUrl());
        candidateProfile.setPhoneNumber(request.getPhoneNumber());
        candidateProfile.setUserRoles(Set.of(UserRole.CANDIDATE));
        candidateProfile.setMarketplaceQuota(appConfig.getMaxMarketPlaceQuota());

        UserProfile updatedCandidateProfile = subscriptionService.handleUserSignUp(candidateProfile);
        userProfileDAO.updateUserProfile(updatedCandidateProfile);
    }

    public boolean userHasRole(final UserProfile userProfile, final UserRole role) {
        return Objects.nonNull(role) &&
                Optional.ofNullable(userProfile)
                        .map(UserProfile::getUserRoles)
                        .map(roles -> roles.contains(role))
                        .orElse(false);
    }

    public List<UserProfile> getUserProfiles(List<String> userIds) {
        return userProfileDAO.getUserProfiles(userIds);
    }

    public List<UserProfile> getUserProfilesExceptHighRisk(List<String> userIds) {
        return userProfileDAO.getUserProfiles(userIds).stream()
            .filter(user -> user.getRiskLevel() != null &&
                (user.getRiskLevel() != RiskLevel.HIGH || user.getUserRiskVerified()))
            .toList();
    }

    @EventListener
    public void handleResumeUpdatedEvent(ResumeUpdatedEvent event) {
        UserProfile userProfile = getUserProfileOrException(event.getUserId());

        UserProfile updatedProfile = userProfile.toBuilder()
                .resumeId(event.getResumeId())
                .resumeScore(event.getResumeScore())
                .build();

        updateUserProfile(updatedProfile);
    }

    private String generateNewUserId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }
}

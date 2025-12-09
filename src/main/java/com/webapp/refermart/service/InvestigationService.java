package com.webapp.refermart.service;

import com.google.gson.GsonBuilder;
import com.webapp.refermart.constant.LLMConstants;
import com.webapp.refermart.controller.request.ReferralRequest;
import com.webapp.refermart.controller.response.InvestigationDTO;
import com.webapp.refermart.dao.InvestigationDAO;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.model.InvestigationStatus;
import com.webapp.refermart.model.ddb.Investigation;
import com.webapp.refermart.model.ddb.Resume;
import com.webapp.refermart.model.ddb.UserProfile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.google.genai.Client;
import com.google.genai.types.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.webapp.refermart.constant.ParameterStoreKeys;
import static com.webapp.refermart.constant.LLMConstants.ModelConstants.GEMMA_3_27_B_IT;
import com.webapp.refermart.util.LLMUtil;

@Slf4j
@Service
public class InvestigationService {

    private final InvestigationDAO investigationDAO;
    private final UserProfileService userProfileService;
    private final ResumeService resumeService;
    private final ParameterStoreService parameterStoreService;
    private final ApplicationService applicationService;

    @Autowired
    public InvestigationService(InvestigationDAO investigationDAO, UserProfileService userProfileService, ResumeService resumeService , ParameterStoreService parameterStoreService, ApplicationService applicationService) {
        this.investigationDAO = investigationDAO;
        this.userProfileService = userProfileService;
        this.resumeService = resumeService;
        this.parameterStoreService = parameterStoreService;
        this.applicationService = applicationService;
    }
    public List<InvestigationDTO> getAllInvestigationDTOs() {
        List<Investigation> investigations = investigationDAO.getAllPendingInvestigations();

        Set<String> userIds = investigations.stream()
            .map(Investigation::getUserId)
            .collect(Collectors.toSet());

        List<UserProfile> userProfiles = userProfileService.getUserProfiles(new ArrayList<>(userIds));
        Map<String, UserProfile> userProfileMap = userProfiles.stream()
            .collect(Collectors.toMap(UserProfile::getUserId, Function.identity()));

        List<String> resumeIds = userProfiles.stream()
            .map(UserProfile::getResumeId)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());

        Map<String, Resume> resumeMap = resumeService.getResumes(resumeIds).stream()
            .collect(Collectors.toMap(Resume::getResumeId, Function.identity()));

        return investigations.stream()
            .map(investigation -> {
                UserProfile profile = userProfileMap.get(investigation.getUserId());
                Resume resume = null;

                if (profile != null && profile.getResumeId() != null) {
                    resume = resumeMap.get(profile.getResumeId());
                }

                return InvestigationDTO.builder()
                    .investigation(investigation)
                    .userProfile(profile)
                    .resume(resume)
                    .build();
            })
            .collect(Collectors.toList());
    }

    public void updateInvestigationStatus(String userId, InvestigationStatus newStatus, Boolean isVerified) {
        if(newStatus == null || isVerified == null) {
            throw new InvalidInputException("Investigation status cannot be null");
        }

        Optional<Investigation> optionalInvestigation = investigationDAO.fetch(userId);

        if (optionalInvestigation.isEmpty()) {
            throw new IllegalArgumentException("Investigation not found for userId: " + userId);
        }

        Investigation investigation = optionalInvestigation.get();
        investigation.setStatus(newStatus);
        investigation.setUpdatedAt(Instant.now());
        investigationDAO.update(investigation);

        Optional<UserProfile> optionalProfile = userProfileService.getUserProfile(userId);

        if (optionalProfile.isPresent()) {
            UserProfile profile = optionalProfile.get();
            profile.setUserRiskVerified(isVerified);
            userProfileService.updateUserProfile(profile);
        } else {
            throw new IllegalArgumentException("UserProfile not found for userId: " + userId);
        }

        if(isVerified) {
            investigation.getApplicationRequests().forEach(applicationRequest ->
                applicationService.createApplication(
                    ReferralRequest.builder()
                        .candidateId(investigation.getUserId())
                        .companyId(applicationRequest.getCompanyId())
                        .jobLink(applicationRequest.getJobLink())
                        .premiumUser(applicationRequest.isPremiumUser())
                        .writeUp(applicationRequest.getWriteUp())
                        .build(),
                    false
                )
            );
        }
    }

    public void runWeeklyInvestigationAudit() {
        List<InvestigationDTO> pendingInvestigations = getAllInvestigationDTOs();
        for(InvestigationDTO investigationDTO : pendingInvestigations) {
            try{
                String prompt = personalisedPrompt(investigationDTO);
                Map<String, String> response = getLLMResponse(prompt);
                if(response.get("verdict").equalsIgnoreCase("GENUINE")){
                    updateInvestigationStatus(investigationDTO.getUserProfile().getUserId(), InvestigationStatus.COMPLETED, Boolean.TRUE);
                }else if(response.get("verdict").equalsIgnoreCase("FRAUDULENT")){
                    /*
                    TO DO - call update method for suspicious user
                     */
                }
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        }
    }

    private String personalisedPrompt(InvestigationDTO investigationDTO) {
        StringBuilder prompt = new StringBuilder();
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        prompt.append(LLMConstants.PromptTemplates.USER_INVESTIGATION_PROMPT);
        if (investigationDTO.getUserProfile() != null) {
            prompt.append("USER PROFILE:\n");
            prompt.append(gson.toJson(investigationDTO.getUserProfile()));
            prompt.append("\n\n");
        }
        if (investigationDTO.getInvestigation() != null) {
            prompt.append("INVESTIGATION CONTEXT:\n");
            prompt.append(gson.toJson(investigationDTO.getInvestigation().getApplicationRequests()));
            prompt.append("\n\n");
        }
        if (investigationDTO.getResume() != null && investigationDTO.getResume().getParsedData() != null) {
            prompt.append("PARSED RESUME DATA:\n");
            prompt.append(gson.toJson(investigationDTO.getResume().getParsedData()));
            prompt.append("\n\n");
        }

        prompt.append("=== END OF USER DATA ===\n\n");
        prompt.append("Based on the above information, analyze whether this user appears to be genuine or not. ");
        prompt.append("Your response must be in the exact JSON format specified above.");

        return prompt.toString();
    }

    private Map<String, String> getLLMResponse(String prompt) {
        try (Client client = Client.builder()
                .apiKey(parameterStoreService.getParameterValue(ParameterStoreKeys.GEMINI_API_KEY))
                .build()) {

            List<Content> contents = List.of(Content.builder()
                    .role("user")
                    .parts(List.of(Part.fromText(prompt)))
                    .build());

            GenerateContentResponse generateContent = client.models.generateContent(GEMMA_3_27_B_IT, contents, GenerateContentConfig.builder()
                    .responseMimeType("text/plain")
                    .build());

            String cleanedJson = LLMUtil.getCleanedJsonFromLLMResponse(generateContent);
            return new Gson().fromJson(cleanedJson, new TypeToken<Map<String, String>>() {}.getType());

        } catch (Exception e) {
            throw new ServiceException("Error generating LLM response", e);
        }
    }
}

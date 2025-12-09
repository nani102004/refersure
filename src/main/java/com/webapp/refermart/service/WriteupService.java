package com.webapp.refermart.service;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import com.webapp.refermart.constant.LLMConstants;
import com.webapp.refermart.constant.ParameterStoreKeys;
import com.webapp.refermart.constant.RateLimitConfig;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.model.ddb.CompanyDetails;
import com.webapp.refermart.model.ddb.Resume;
import com.webapp.refermart.model.ddb.UserProfile;
import com.webapp.refermart.util.LLMUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class WriteupService {

    private final ParameterStoreService parameterStoreService;
    private final CompanyDetailsService companyDetailsService;
    private final UserProfileService userProfileService;
    private final ResumeService resumeService;
    private final RateLimitService rateLimitService;

    @Autowired
    public WriteupService(ParameterStoreService parameterStoreService,
                          CompanyDetailsService companyDetailsService,
                          UserProfileService userProfileService,
                          ResumeService resumeService,
                          RateLimitService rateLimitService) {
        this.parameterStoreService = parameterStoreService;
        this.companyDetailsService = companyDetailsService;
        this.userProfileService = userProfileService;
        this.resumeService = resumeService;
        this.rateLimitService = rateLimitService;
    }

    private String getRandomModel() {
        Random random = new Random();
        return LLMConstants.ModelConstants.ALL_MODELS.get(random.nextInt(LLMConstants.ModelConstants.ALL_MODELS.size()));
    }

    public String generateWriteup(String companyId, String userId) {
        try {
            boolean allowed = rateLimitService.isAllowed(
                RateLimitConfig.USER_COMPANY_WRITEUP_LIMIT,
                Map.of("userId", userId, "companyId", companyId)
            );

            if (!allowed) {
                throw new ServiceException("Too many requests", "You can only generate one write-up per company every 30 minutes");
            }

            CompanyDetails company = companyDetailsService.getCompanyDetailsOrException(companyId);
            UserProfile user = userProfileService.getUserProfileOrException(userId);
            Resume resume = resumeService.getResumeOrException(user.getResumeId());

            Map<String, Object> parsedData = resume.getParsedData();
            if (parsedData == null || parsedData.isEmpty()) {
                throw new ServiceException("Resume data missing", "Resume data is incomplete");
            }

            String prompt = buildPrompt(user, company, parsedData);

            log.info(prompt);

            return generateLLMResponse(prompt);

        } catch (ServiceException se) {
            throw se;
        } catch (Exception e) {
            log.error("Error generating writeup for userId={}, companyId={}", userId, companyId, e);
            throw new ServiceException("Writeup generation failed", "Unable to generate writeup");
        }
    }

    private String buildPrompt(UserProfile user, CompanyDetails company, Map<String, Object> parsedData) {
        String name = user.getName();
        String companyName = company.getName();
        String domain = company.getIndustryType();

        List<Map<String, String>> educationList = (List<Map<String, String>>) parsedData.getOrDefault("education", List.of());
        String education = educationList.stream()
            .map(e -> e.getOrDefault("degree", "") + " at " + e.getOrDefault("institute", ""))
            .filter(s -> !s.trim().isEmpty())
            .collect(Collectors.joining(", "));

        List<Map<String, Object>> experienceList = (List<Map<String, Object>>) parsedData.getOrDefault("experience", List.of());

        int moe = experienceList.stream()
            .mapToInt(e -> {
                Object months = e.get("total_months_worked");
                return (months instanceof Number) ? ((Number) months).intValue() : 0;
            }).sum();

        List<String> companiesList = (List<String>) parsedData.getOrDefault("companies", List.of());
        String companies = String.join(", ", companiesList);

        List<String> skillsList = (List<String>) parsedData.getOrDefault("skills", List.of());
        String skills = String.join(", ", skillsList);

        return LLMConstants.PromptTemplates.WRITE_UP_PROMPT
            .replace("{name}", name)
            .replace("{companyName}", companyName)
            .replace("{domain}", domain)
            .replace("{education}", education)
            .replace("{moe}", String.valueOf(moe))
            .replace("{companies}", companies)
            .replace("{skills}", skills);
    }
    private String generateLLMResponse(String prompt) {
        try (Client client = Client.builder()
            .apiKey(parameterStoreService.getParameterValue(ParameterStoreKeys.GEMINI_API_KEY))
            .build()) {

            List<Content> contents = List.of(Content.builder()
                .role("user")
                .parts(List.of(Part.fromText(prompt)))
                .build());

            GenerateContentResponse response = client.models.generateContent(
                getRandomModel(),
                contents,
                GenerateContentConfig.builder()
                    .responseMimeType("text/plain")
                    .build()
            );

            return LLMUtil.getCleanedJsonFromLLMResponse(response);
        } catch (Exception e) {
            throw new ServiceException("Error generating LLM response", e);
        }
    }
}
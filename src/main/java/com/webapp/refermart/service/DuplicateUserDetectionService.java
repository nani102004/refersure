package com.webapp.refermart.service;

import com.google.genai.types.Part;
import com.google.gson.*;
import com.webapp.refermart.constant.LLMConstants;
import com.webapp.refermart.constant.ParameterStoreKeys;
import com.webapp.refermart.dao.ResumeDAO;
import com.webapp.refermart.dao.UserProfileDAO;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.model.ddb.Resume;
import com.webapp.refermart.model.ddb.UserProfile;
import com.webapp.refermart.tableMetadata.ResumeMetadata;
import com.webapp.refermart.util.LLMUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.google.genai.Client;
import com.google.genai.types.*;


import java.time.Duration;
import java.time.Instant;
import java.util.*;

import static com.webapp.refermart.constant.LLMConstants.ModelConstants.GEMMA_3_27_B_IT;

@Slf4j
@Service
public class DuplicateUserDetectionService {

    private final ResumeDAO resumeDAO;
    private final UserProfileDAO userProfileDAO;
    private final ParameterStoreService parameterStoreService;

    @Autowired
    public DuplicateUserDetectionService(ResumeDAO resumeDAO, UserProfileDAO userProfileDAO, ParameterStoreService parameterStoreService) {
        this.resumeDAO = resumeDAO;
        this.userProfileDAO = userProfileDAO;
        this.parameterStoreService = parameterStoreService;
    }

    public void handleUserAuthenticity(Resume resume) {
        List<Resume> resumes=getResumesByUserIdentificationKeyInLastTwoMonths(resume.getUserIdentificationKey()) ;
        if (resumes == null || resumes.isEmpty()) return;
        List<Resume> otherResumes = resumes.stream()
                .filter(r -> r.getUserId() != null && !r.getUserId().equals(resume.getUserId()))
                .toList();
        List<String> usersToBlock = new ArrayList<>();
        for (int i = 0; i < otherResumes.size(); i += 2) {
            Resume r1 = otherResumes.get(i);
            Resume r2 = (i + 1 < otherResumes.size()) ? otherResumes.get(i + 1) : null;

            List<Map<String, Object>> payload = new ArrayList<>();
            payload.add(resume.getParsedData());
            payload.add(r1.getParsedData());
            if (r2 != null) payload.add(r2.getParsedData());

            Set<String> matchedUserIds = getMatchingUserIdsFromLLM(payload, resume.getUserId(), r1, r2);
            usersToBlock.addAll(matchedUserIds);
        }
        if (usersToBlock.isEmpty()) {
            return ;
        }
        usersToBlock.add(resume.getUserId());
        blockUser(usersToBlock);
    }

    private Set<String> getMatchingUserIdsFromLLM(List<Map<String, Object>> resumeDataList, String originalUserId, Resume r1, Resume r2) {


        try (Client client = Client.builder()
                .apiKey(parameterStoreService.getParameterValue(ParameterStoreKeys.GEMINI_API_KEY))
                .build()) {

            List<Part> parts = new ArrayList<>();
            parts.add(Part.fromText(LLMConstants.PromptTemplates.DUPLICATE_USER_DETECTION_PROMPT));
            parts.add(Part.fromText(new Gson().toJson(resumeDataList)));

            List<Content> contents = List.of(
                    Content.builder()
                            .role("user")
                            .parts(parts)
                            .build()
            );

            GenerateContentResponse response = client.models.generateContent(GEMMA_3_27_B_IT, contents,
                    GenerateContentConfig.builder().responseMimeType("text/plain").build());

            String cleanedJson = LLMUtil.getCleanedJsonFromLLMResponse(response);
            JsonObject jsonResponse = JsonParser.parseString(cleanedJson).getAsJsonObject();

            JsonArray matches = jsonResponse.getAsJsonArray("matches");
            Set<String> matchedUserIds = new HashSet<>();

            for (JsonElement match : matches) {
                int matchedIndex = match.getAsInt();
                if (matchedIndex == 1) matchedUserIds.add(r1.getUserId());
                else if (matchedIndex == 2 && r2 != null) matchedUserIds.add(r2.getUserId());
            }

            return matchedUserIds;

        } catch (Exception e) {
            log.error("Error while calling LLM for user authenticity", e);
            return Collections.emptySet();
        }
    }

    private List<Resume> getResumesByUserIdentificationKeyInLastTwoMonths(String key) {
        long cutoffTimestamp = Instant.now().minus(Duration.ofDays(60)).toEpochMilli();
        return resumeDAO.getItemsFromIndexWithSortKeyRange(ResumeMetadata.userIdentificationKeyIndexName,key,cutoffTimestamp,"createdAt") ;
    }

    private void blockUser(List<String> usersToBlock) {
        for (String userId : usersToBlock) {
            try {
                UserProfile profile = userProfileDAO.getUserProfile(userId).orElseThrow(() -> new ServiceException("User profile not found"));
                if (Boolean.TRUE.equals(profile.getIsDuplicateAccount())) continue;
                profile.setIsDuplicateAccount(true);
                userProfileDAO.updateUserProfile(profile);
            } catch (Exception e) {
                log.warn("Failed to block user with userId {}: {}", userId, e.getMessage());
            }
        }
    }
}

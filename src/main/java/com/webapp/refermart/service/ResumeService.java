package com.webapp.refermart.service;

import autovalue.shaded.com.google.common.collect.ImmutableList;
import com.google.genai.Client;
import com.google.genai.types.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.webapp.refermart.configuration.AppConfig;
import com.webapp.refermart.constant.ParameterStoreKeys;
import com.webapp.refermart.dao.ResumeDAO;
import com.webapp.refermart.event.ResumeUpdatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.model.ddb.Resume;
import com.webapp.refermart.model.ddb.UserProfile;
import com.webapp.refermart.util.DateTimeUtil;
import com.webapp.refermart.util.LLMUtil;
import lombok.Builder;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import static com.webapp.refermart.constant.LLMConstants.ModelConstants.GEMMA_3_27_B_IT;
import static com.webapp.refermart.constant.LLMConstants.PromptTemplates.*;

@Service
public class ResumeService {
    private final FileService fileService;
    private final ResumeDAO resumeDAO;
    private final ParameterStoreService parameterStoreService;
    private final CandidateRiskService candidateRiskService;
    private final QueueService queueService;
    private final AppConfig appConfig;
    private final DuplicateUserDetectionService duplicateUserDetectionService;
    private final ApplicationEventPublisher eventPublisher;

    public ResumeService(
            final FileService fileService,
            final ResumeDAO resumeDAO,
            final ParameterStoreService parameterStoreService,
            final CandidateRiskService candidateRiskService,
            QueueService queueService,
            AppConfig appConfig,
            DuplicateUserDetectionService duplicateUserDetectionService,
            ApplicationEventPublisher eventPublisher) {
        this.fileService = fileService;
        this.resumeDAO = resumeDAO;
        this.candidateRiskService = candidateRiskService;
        this.parameterStoreService = parameterStoreService;
        this.queueService = queueService;
        this.appConfig = appConfig;
        this.duplicateUserDetectionService = duplicateUserDetectionService;
        this.eventPublisher = eventPublisher;
    }

    private String generateNewResumeId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    public Optional<Resume> getResume(final String key) {
        return resumeDAO.fetch(key);
    }

    public Resume getResumeOrException(final String key) {
        return getResume(key)
                .orElseThrow(() ->
                        new InvalidInputException("No resume found for key - " + key, "Resume not found"));
    }

    public List<Resume> getResumes(List<String> resumeIds) {
        return resumeDAO.getItemsByKeys(resumeIds);
    }

    public Resume create(final String userId, final String resumeFileKey) {
        Resume resume = Resume.builder()
                .resumeId(generateNewResumeId())
                .userId(userId)
                .resumeFileKey(resumeFileKey)
                .createdAt(Instant.now().toEpochMilli())
                .build();

        resumeDAO.create(resume);

        queueService.sendMessage(appConfig.getResumeParsingQueueName(), resume.getResumeId());

        return resume;
    }

    public void parseResume(final String resumeId) {
        final ResumeWithFile resumeWithFile = getResumeWithFile(resumeId);
        final Resume resume = resumeWithFile.resume();
        final byte[] resumeFileBytes = resumeWithFile.resumeFileBytes();

        Map<String, Object> map = getLLMResponse(resumeFileBytes, String.format(RESUME_PARSING_PROMPT, DateTimeUtil.getCurrentMonthYear()));

        resume.setParsedData(map);
        List<String> normalizedInstitutes = getNormalizedList(map, "normalized_institutes");
        List<String> normalizedCompanies = getNormalizedList(map, "normalized_companies");
        String key = generateFingerprintKey(resume.getUserId(), normalizedInstitutes, normalizedCompanies);
        resume.setUserIdentificationKey(key);
        resumeDAO.update(resume);
        candidateRiskService.evaluateRisk(resume);
        duplicateUserDetectionService.handleUserAuthenticity(resume);
    }

    public void parseResumeWithFeedback(final String resumeId) {
        final ResumeWithFile resumeWithFile = getResumeWithFile(resumeId);
        final Resume resume = resumeWithFile.resume();
        final String userId = resume.getUserId();
        final byte[] resumeFileBytes = resumeWithFile.resumeFileBytes();

        Map<String, Object> map = getLLMResponse(resumeFileBytes, String.format(RESUME_EXTRACTION_PROMPT, DateTimeUtil.getCurrentMonthYear()));

        List<String> resumeFeedback = Optional.ofNullable(map.get("resumeFeedback"))
                .filter(val -> val instanceof List<?>)
                .map(val -> (List<?>) val)
                .map(list -> list.stream()
                        .filter(item -> item instanceof String)
                        .map(item -> (String) item)
                        .collect(Collectors.toList()))
                .orElseThrow(() -> new ServiceException("Resume feedback not found or is not a list of strings", "We couldn't get the resume feedback"));
        map.remove("resumeFeedback");

        Integer resumeScore = getResumeScoreFromResponse(map);

        resume.setParsedData(map);
        List<String> normalizedInstitutes = getNormalizedList(map, "normalized_institutes");
        List<String> normalizedCompanies = getNormalizedList(map, "normalized_companies");
        String key = generateFingerprintKey(resume.getUserId(), normalizedInstitutes, normalizedCompanies);
        resume.setUserIdentificationKey(key);
        resume.setResumeFeedback(resumeFeedback);
        resume.setResumeScore(resumeScore);
        resumeDAO.update(resume);
        candidateRiskService.evaluateRisk(resume);
        duplicateUserDetectionService.handleUserAuthenticity(resume);

        updateUserProfileWithResume(userId, resume.getResumeId(), resumeScore);
    }

    private static Integer getResumeScoreFromResponse(Map<String, Object> map) {
        return Optional.ofNullable(map.remove("resumeScore"))
                .filter(val -> val instanceof Number)
                .map(val -> ((Number) val).intValue())
                .orElseThrow(() -> new ServiceException(
                        "Resume score not found or is not a number",
                        "We couldn't get the resume score"
                ));
    }

    public void resumeFeedback(final String resumeId) {
        final ResumeWithFile resumeWithFile = getResumeWithFile(resumeId);
        final Resume resume = resumeWithFile.resume();
        final byte[] resumeFileBytes = resumeWithFile.resumeFileBytes();

        Map<String, List<String>> map = getLLMResponse(resumeFileBytes, RESUME_FEEDBACK_ONLY_PROMPT);

        List<String> feedback = Optional.ofNullable(map.get("resumeFeedback"))
                .orElseThrow(() -> new ServiceException("Resume feedback not found in LLM response", "We couldn't get the resume feedback"));

        resume.setResumeFeedback(feedback);
        resumeDAO.update(resume);
        candidateRiskService.evaluateRisk(resume);
    }

    private ResumeWithFile getResumeWithFile(String resumeId) {
        if (resumeId == null || resumeId.trim().isEmpty()) {
            throw new InvalidInputException("Resume ID cannot be null or empty");
        }

        Resume resume = getResumeOrException(resumeId);

        String resumeFileKey = Optional.ofNullable(resume.getResumeFileKey())
                .orElseThrow(() -> new IllegalStateException("Resume file key not found"));

        byte[] resumeFileBytes = fileService.downloadFileAsBytes(resumeFileKey);

        return ResumeWithFile.builder()
                .resume(resume)
                .resumeFileBytes(resumeFileBytes)
                .build();
    }

    private <T> Map<String, T> getLLMResponse(final byte[] fileBytes, final String prompt) {
        try (Client client = Client.builder()
                .apiKey(parameterStoreService.getParameterValue(ParameterStoreKeys.GEMINI_API_KEY))
                .build()
        ) {
            String[] fileMetaData = LLMUtil.uploadFile(client, fileBytes, UploadFileConfig
                    .builder()
                    .mimeType("application/pdf")
                    .build());

            List<Content> contents = ImmutableList.of(
                    Content.builder()
                            .role("user")
                            .parts(ImmutableList.of(
                                            Part.fromUri(fileMetaData[0], fileMetaData[1]),
                                            Part.fromText(prompt)
                                    )
                            ).build()
            );

            GenerateContentResponse generateContent = client.models.generateContent(GEMMA_3_27_B_IT, contents, GenerateContentConfig.builder()
                    .responseMimeType("text/plain")
                    .build());

            String cleanedJson = LLMUtil.getCleanedJsonFromLLMResponse(generateContent);

            Gson gson = new Gson();

            Type type = new TypeToken<Map<String, T>>() {
            }.getType();

            return gson.fromJson(
                    cleanedJson, type
            );
        }
    }

    @Builder
    private record ResumeWithFile(Resume resume, byte[] resumeFileBytes) {
    }
    private List<String> getNormalizedList(Map<String, Object> map, String key) {
        return Optional.ofNullable(map.get(key))
                .filter(val -> val instanceof List<?>)
                .map(val -> (List<?>) val)
                .map(list -> list.stream()
                        .filter(item -> item instanceof String)
                        .map(item -> ((String) item).trim().toUpperCase())
                        .sorted()
                        .collect(Collectors.toList()))
                .orElse(Collections.emptyList());
    }

    private String generateFingerprintKey(String username, List<String> institutes, List<String> companies) {
        String topInstitute = institutes.isEmpty() ? "NA" : institutes.get(0);
        String topCompany = companies.isEmpty() ? "NA" : companies.get(0);
        return (username.trim().toLowerCase() + "#" + topInstitute + "#" + topCompany).toLowerCase();
    }

    private void updateUserProfileWithResume(String userId, String resumeId, Integer resumeScore) {
        ResumeUpdatedEvent event = ResumeUpdatedEvent.builder()
                .userId(userId)
                .resumeId(resumeId)
                .resumeScore(resumeScore)
                .build();
        eventPublisher.publishEvent(event);
    }
}

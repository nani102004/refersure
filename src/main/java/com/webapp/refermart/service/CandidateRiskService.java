package com.webapp.refermart.service;

import com.webapp.refermart.dao.UserProfileDAO;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.model.RiskLevel;
import com.webapp.refermart.model.ddb.Resume;
import com.webapp.refermart.model.ddb.UserProfile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class CandidateRiskService {

    private final UserProfileDAO userProfileDAO;

    public CandidateRiskService(UserProfileDAO userProfileDAO) {
        this.userProfileDAO = userProfileDAO;
    }

    public void evaluateRisk(Resume resume) {
        UserProfile userProfile = userProfileDAO.getUserProfile(resume.getUserId())
            .orElseThrow(() -> new InvalidInputException("No user profile found for userId - " + resume.getUserId(), "User not found"));

        RiskLevel riskLevel = evaluateComprehensiveRisk(userProfile, resume);
        userProfile.setRiskLevel(riskLevel);

        userProfileDAO.updateUserProfile(userProfile);
    }

    private RiskLevel evaluateComprehensiveRisk(UserProfile user, Resume resume) {
        String userName = user.getName();
        Map<String, String> oauth = user.getOauthAttributes();
        String oauthName = oauth.getOrDefault("name", "");

        Map<String, Object> parsedData = resume.getParsedData();

        String resumeName = (String) parsedData.get("name");
        String resumeEmail = (String) parsedData.get("email");

        List<String> socials = Collections.emptyList();
        List<Object> experience = Collections.emptyList();
        List<Object> education = Collections.emptyList();
        List<Object> projects = Collections.emptyList();

        try {
            socials = (List<String>) parsedData.get("socials");
            experience = (List<Object>) parsedData.get("experience");
            education = (List<Object>) parsedData.get("education");
            projects = (List<Object>) parsedData.get("projects");
        } catch (Exception e) {
            log.warn("Error while parsing resume structured fields: {}", e.getMessage(), e);
        }

        int riskScore = 0;

        if (user.getCountryCode() == null || !"IN".equalsIgnoreCase(user.getCountryCode().getAlpha2())) {
            riskScore += 10;
        }

        if (resumeEmail == null || !resumeEmail.equalsIgnoreCase(user.getEmailId())) {
            riskScore += 20;
        }

        if (resumeName == null || userName == null ||
            !resumeName.toLowerCase().contains(userName.toLowerCase()) ||
            !oauthName.toLowerCase().contains(userName.toLowerCase())) {
            riskScore += 20;
        }

        if (oauthName.toLowerCase().matches(".*(\\d+|test|demo|temp|user|admin|null|unknown|abc|xyz|asdf|qwerty|dummy|guest|name).*")) {
            riskScore += 10;
        }

        if (socials == null || socials.isEmpty()) {
            riskScore += 10;
        }

        if (experience == null || experience.isEmpty()) {
            riskScore += 10;
        }

        if (education == null || education.isEmpty()) {
            riskScore += 10;
        }

        if (projects == null || projects.isEmpty()) {
            riskScore += 10;
        }

        log.info("Total risk score for user {}: {}", user.getUserId(), riskScore);

        if (riskScore >= 70) {
            return RiskLevel.HIGH;
        } else if (riskScore >= 30) {
            return RiskLevel.MEDIUM;
        } else {
            return RiskLevel.LOW;
        }
    }
}

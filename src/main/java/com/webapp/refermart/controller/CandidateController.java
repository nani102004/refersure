package com.webapp.refermart.controller;

import com.nimbusds.oauth2.sdk.util.StringUtils;
import com.webapp.refermart.context.UserContextProvider;
import com.webapp.refermart.controller.request.candidate.UpdateCandidateRequest;
import com.webapp.refermart.controller.request.llm.LLMWriteupRequest;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.model.ddb.UserProfile;
import com.webapp.refermart.service.UserProfileService;
import com.webapp.refermart.service.WriteupService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.webapp.refermart.constant.SecurityConstants.CANDIDATE_ENDPOINT_PREFIX;

@Slf4j
@RestController
@RequestMapping(CANDIDATE_ENDPOINT_PREFIX)
public class CandidateController {

    private final UserProfileService userProfileService;
    private final WriteupService writeupService;

    @Autowired
    public CandidateController(UserProfileService userProfileService, WriteupService writeupService) {
        this.userProfileService = userProfileService;
        this.writeupService = writeupService;
    }

    @GetMapping("/dashboard")
    public String candidateHome() {
        return "Welcome to Candidate Dashboard!";
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserProfile> getCandidate(@PathVariable String userId) {
        try {
            if (StringUtils.isBlank(userId)) {
                throw new InvalidInputException("User ID cannot be empty", "Invalid user ID provided");
            }
            return userProfileService.getUserProfile(userId)
                    .map(ResponseEntity::ok)
                    .orElseThrow(() -> new InvalidInputException(
                        "Candidate not found: " + userId,
                        "No candidate found with this ID"
                    ));
        } catch (InvalidInputException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException(
                "Failed to fetch candidate: " + userId,
                "Unable to retrieve candidate information"
            );
        }
    }

    @PutMapping("/{userId}")
    public ResponseEntity<UserProfile> updateCandidate(
            @PathVariable String userId,
            @RequestBody @Valid UpdateCandidateRequest request) {
        try {
            if (StringUtils.isBlank(userId)) {
                throw new InvalidInputException("User ID cannot be empty", "Invalid user ID provided");
            }
            if (request == null) {
                throw new InvalidInputException("Request cannot be null");
            }
            UserProfile profile = userProfileService.updateCandidateProfile(userId, request);
            return ResponseEntity.ok(profile);
        } catch (InvalidInputException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("Failed to update candidate", e);
        }
    }

    @PostMapping("/generate-writeup/{companyId}")
    public ResponseEntity<String> generateWriteup(@PathVariable("companyId") String companyId) {
        final String userId = UserContextProvider.getUserIdOrException();
        String writeup = writeupService.generateWriteup(companyId, userId);
        return ResponseEntity.ok(writeup);
    }

}
package com.webapp.refermart.controller;

import com.webapp.refermart.model.UserRole;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.webapp.refermart.controller.request.FeedbackDTO;
import com.webapp.refermart.service.FeedbackService;
import static com.webapp.refermart.constant.SecurityConstants.FEEDBACK_ENDPOINT_PREFIX;

@RestController
@RequestMapping(FEEDBACK_ENDPOINT_PREFIX)
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public ResponseEntity<Void> submitFeedback(@RequestBody FeedbackDTO payload) {
        String feedbackText = payload.getFeedback();
        UserRole userCurrentRole = payload.getUserCurrentRole();
        feedbackService.sendFeedbackNotification(feedbackText,userCurrentRole);
        return ResponseEntity.ok().build();
    }
}
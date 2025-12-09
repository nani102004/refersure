package com.webapp.refermart.service;

import static com.webapp.refermart.template.EmailTemplate.FEEDBACK_EMAIL_TEMPLATE;
import com.webapp.refermart.configuration.AppConfig;
import com.webapp.refermart.model.UserRole;
import org.springframework.stereotype.Service;
import com.webapp.refermart.context.UserContextProvider;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.model.ddb.UserProfile;

@Service
public class FeedbackService {

    private final UserProfileService userProfileService;
    private final EmailService emailService;
    private final AppConfig appConfig;

    public FeedbackService(UserProfileService userProfileService, EmailService emailService, AppConfig appConfig) {
        this.userProfileService = userProfileService;
        this.emailService = emailService;
        this.appConfig = appConfig;
    }

    public void sendFeedbackNotification(String emailBodyText, UserRole userCurrentRole) {
        String userId = UserContextProvider.getUserIdOrException();
        try {
            UserProfile userProfile = userProfileService.getUserProfileOrException(userId);
            String fromEmail = userProfile.getEmailId();
            String toEmail = appConfig.getSenderEmail();

            sendFeedbackEmail(toEmail, fromEmail, userId, userCurrentRole, emailBodyText);

        } catch (Exception e) {
            throw new ServiceException("Error occurred while sending user feedback userId:" + userId, e, "Failed to send feedback");
        }
    }

    private void sendFeedbackEmail(String toEmail, String fromEmail, String userId, UserRole userCurrentRole, String feedbackText) {
        final String subject = FEEDBACK_EMAIL_TEMPLATE.getSubject();
        final String bodyText = String.format(
                FEEDBACK_EMAIL_TEMPLATE.getBodyText(),
                userId, fromEmail, userCurrentRole, feedbackText
        );
        final String bodyHtml = String.format(
                FEEDBACK_EMAIL_TEMPLATE.getBodyHtml(),
                userId, fromEmail, userCurrentRole, feedbackText
        );

        emailService.sendEmail(
                toEmail,
                fromEmail,
                subject,
                bodyText,
                bodyHtml,
                FEEDBACK_EMAIL_TEMPLATE.getTags()
        );
    }
}
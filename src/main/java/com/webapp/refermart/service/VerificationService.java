package com.webapp.refermart.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.webapp.refermart.configuration.AppConfig;
import com.webapp.refermart.constant.EmailConstants;
import com.webapp.refermart.constant.ParameterStoreKeys;
import com.webapp.refermart.controller.request.ReferralVerificationRequest;
import com.webapp.refermart.dao.ApplicationDAO;
import com.webapp.refermart.dao.ReferralVerificationDAO;
import com.webapp.refermart.dao.UserProfileDAO;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.model.UserRole;
import com.webapp.refermart.model.ddb.*;
import com.webapp.refermart.model.ddb.ReferralVerification.VerificationStatus;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.scheduler.SchedulerClient;
import software.amazon.awssdk.services.scheduler.model.CreateScheduleRequest;
import software.amazon.awssdk.services.scheduler.model.FlexibleTimeWindow;
import software.amazon.awssdk.services.scheduler.model.FlexibleTimeWindowMode;
import software.amazon.awssdk.services.scheduler.model.Target;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static com.webapp.refermart.template.NotificationTemplate.CANDIDATE_VERIFY_REFERRAL;

@Slf4j
@Service
public class VerificationService {
     private final ReferralVerificationDAO referralVerificationDAO;
     private final ApplicationDAO applicationDAO;
     private final UserProfileDAO userProfileDAO;
     private final EmailService emailService;
     private final SchedulerClient schedulerClient;
     private final SqsClient sqsClient;
     private static final ObjectMapper objectMapper = new ObjectMapper();
     private final String groupName;
     private final String arn ;
     private final String roleArn ;
    private final String dlqURL;
    private final CompanyDetailsService companyDetailsService;
    private final ParameterStoreService parameterStoreService;
    private final AppConfig appConfig;
    private final NotificationService notificationService;


    @Autowired
    public VerificationService (ReferralVerificationDAO referralVerificationDAO
            , ApplicationDAO applicationDAO
            , UserProfileDAO userProfileDAO
            , EmailService emailService
            , SchedulerClient schedulerClient
            , SqsClient sqsClient
    , @Value("${app.referralVerification.cloudEvent.groupName}") String groupName
    , @Value("${app.referralVerification.cloudEvent.arn}") String arn
    , @Value("${app.referralVerification.cloudEvent.roleArn}") String roleArn
        , @Value("${app.referralVerification.dlqURL}") String dlqURL, CompanyDetailsService companyDetailsService, ParameterStoreService parameterStoreService, AppConfig appConfig, NotificationService notificationService)
    {
        this.referralVerificationDAO=referralVerificationDAO ;
        this.applicationDAO=applicationDAO ;
        this.userProfileDAO=userProfileDAO ;
        this.emailService=emailService ;
        this.schedulerClient=schedulerClient ;
        this.sqsClient=sqsClient ;
        this.groupName=groupName ;
        this.arn=arn ;
        this.roleArn=roleArn ;
        this.dlqURL=dlqURL ;
        this.companyDetailsService = companyDetailsService;
        this.parameterStoreService = parameterStoreService;
        this.appConfig = appConfig;
        this.notificationService = notificationService;
    }

    @Value("${verification.max.retries:4}")
    private int maxRetries;

    private static final DateTimeFormatter AWS_AT_FORMATTER = DateTimeFormatter
            .ofPattern("yyyy-MM-dd'T'HH:mm:ss")
            .withZone(ZoneOffset.UTC);

    private String createPayload(String eventType, String applicationId, String referrerId) {
        try {
            return objectMapper.writeValueAsString(Map.of(
                    "eventType", eventType,
                    "applicationId", applicationId,
                    "referrerId", referrerId
            ));
        } catch (Exception e) {
            throw new ServiceException("Error while serializing event to JSON", e);
        }
    }


    private void scheduleEvent(String scheduleName, Instant triggerTime, String payload) {
        String formattedTime =  AWS_AT_FORMATTER.format(triggerTime);
        CreateScheduleRequest createScheduleRequest = CreateScheduleRequest.builder()
                .name(scheduleName)
                .groupName(groupName)
                .scheduleExpression("at(" + formattedTime + ")")
                .flexibleTimeWindow(FlexibleTimeWindow.builder()
                        .mode(FlexibleTimeWindowMode.OFF)
                        .build())
                .target(Target.builder()
                        .arn(arn)
                        .roleArn(roleArn)
                        .input(payload)
                        .build())
                .build();

        schedulerClient.createSchedule(createScheduleRequest);
    }


    public void handleVerificationEvent(ReferralVerificationRequest referralVerificationRequest)  {
        UserProfile referrerProfile = userProfileDAO.getUserProfile(referralVerificationRequest.getReferrerId())
                .orElseThrow(() -> new InvalidInputException("Invalid referrer profile"));

        if(!referrerProfile.getUserRoles().contains(UserRole.REFERRER)){
            throw new InvalidInputException("User is not referrer");
        }

        ReferralVerification referralVerification=referralVerificationDAO.fetch(referralVerificationRequest.getApplicationId())
                .orElseThrow(()->new InvalidInputException("Invalid application")) ;

        if(referralVerification.getStatus()!=VerificationStatus.PENDING_2FA){
            return ;
        }
        Instant creationTime = Instant.ofEpochMilli(referralVerification.getCreationTimestamp());
        Instant now = Instant.now();
        long daysSinceCreation = ChronoUnit.DAYS.between(creationTime, now);
        if(daysSinceCreation>=6){
            if(referrerProfile.getCreditScore()>=1){
                referrerProfile.setCreditScore(referrerProfile.getCreditScore()-1);
                referrerProfile.setSuccessfulReferrals(referrerProfile.getSuccessfulReferrals()+1);
                referralVerification.setStatus(VerificationStatus.VERIFIED);
                userProfileDAO.updateUserProfile(referrerProfile);
                referralVerificationDAO.update(referralVerification);
            }else{
                String payload=createPayload("RETRY", referralVerificationRequest.getApplicationId(), referralVerificationRequest.getReferrerId());
                Instant retryTriggerTime = now.plus(7, ChronoUnit.DAYS);
                scheduleEvent("retry-" + now.toEpochMilli(), retryTriggerTime, payload);
            }
            return ;
        }

        sendVerificationEmailAndNotification(referralVerificationRequest.getApplicationId());

        String payload=createPayload("VERIFICATION", referralVerificationRequest.getApplicationId(), referralVerificationRequest.getReferrerId());
        Instant verificationTriggerTime = now.plus(2, ChronoUnit.DAYS);
        scheduleEvent("verification-" + now.toEpochMilli(), verificationTriggerTime, payload);
    }

    private void sendVerificationEmailAndNotification(String applicationId) {
        String redirectUrl = appConfig.getWebURL(); //TODO: change to sever url
        Application application = applicationDAO.fetch(applicationId)
            .orElseThrow(() -> new ServiceException("Invalid application"));
        UserProfile candidate = userProfileDAO.getUserProfile(application.getCandidateId())
            .orElseThrow(() -> new ServiceException("Candidate not found"));
        String candidateName = candidate.getName();
        String companyId = application.getCompanyId();
        CompanyDetails companyDetails = companyDetailsService.getCompanyDetailsOrException(companyId);
        String company = companyDetails.getName();
        String yesToken = generateVerificationToken(applicationId, candidate.getUserId(), true);
        String noToken = generateVerificationToken(applicationId, candidate.getUserId(), false);
        String yesLink = redirectUrl + "/verification/verify?token=" + yesToken;
        String noLink = redirectUrl + "/verification/verify?token=" + noToken;
        String bodyText = String.format(
            EmailConstants.ReferralVerificationEmailConstants.BODY_TEXT,
            candidateName, company, yesLink, noLink
        );
        String bodyHtml = String.format(
            EmailConstants.ReferralVerificationEmailConstants.BODY_HTML,
            candidateName, company, yesLink, noLink
        );
        emailService.sendEmail(
            candidate.getEmailId(),
            "abhinav@refersure.com", // TODO: Lets create another mail like - no-reply@refersure.com (SES verified)
            EmailConstants.ReferralVerificationEmailConstants.SUBJECT,
            bodyText,
            bodyHtml,
            EmailConstants.ReferralVerificationEmailConstants.MESSAGE_TAGS
        );
        notificationService.create(
            Notification.builder()
                .userId(candidate.getUserId())
                .type(CANDIDATE_VERIFY_REFERRAL.getType())
                .title(String.format(CANDIDATE_VERIFY_REFERRAL.getTitle(), company))
                .message(String.format(CANDIDATE_VERIFY_REFERRAL.getMessage(), company))
                .actions(
                    List.of(
                        CANDIDATE_VERIFY_REFERRAL.getActions().get(0).toBuilder()
                            .actionPayload(String.format(
                                CANDIDATE_VERIFY_REFERRAL.getActions().get(0).getActionPayload(), redirectUrl, yesToken
                            ))
                            .build(),
                        CANDIDATE_VERIFY_REFERRAL.getActions().get(1).toBuilder()
                            .actionPayload(String.format(
                                CANDIDATE_VERIFY_REFERRAL.getActions().get(1).getActionPayload(), redirectUrl, noToken
                            ))
                            .build()
                    )
                )
                .context(
                    Map.of(
                        CANDIDATE_VERIFY_REFERRAL.getRequiredContextKeys().get(0).getKey(),
                        applicationId,
                        CANDIDATE_VERIFY_REFERRAL.getRequiredContextKeys().get(1).getKey(),
                        candidate.getUserId()
                    )
                )
                .build()
        );
    }

    private String generateVerificationToken(String applicationId, String candidateId, boolean isYes) {
        long expirationMillis = System.currentTimeMillis() + 1000 * 60 * 60 * 48;
        String jwtSecret = parameterStoreService.getParameterValue(ParameterStoreKeys.JWT_SECRET_KEY.getKey());
        return Jwts.builder()
            .claim("applicationId", applicationId)
            .claim("candidateId", candidateId)
            .claim("response", isYes ? "YES" : "NO")
            .setExpiration(new Date(expirationMillis))
            .signWith(SignatureAlgorithm.HS256, jwtSecret.getBytes())
            .compact();
    }

    public void handleRetryEvent(ReferralVerificationRequest referralVerificationRequest)  {
        ReferralVerification referralVerification=referralVerificationDAO.fetch(referralVerificationRequest.getApplicationId())
                .orElseThrow(()->new InvalidInputException("Invalid application")) ;
        if(referralVerification.getStatus()!=VerificationStatus.PENDING_2FA){
            return;
        }
        UserProfile referrerProfile = userProfileDAO.getUserProfile(referralVerificationRequest.getReferrerId())
                .orElseThrow(() -> new InvalidInputException("Invalid referrer profile"));

        if(!referrerProfile.getUserRoles().contains(UserRole.REFERRER)){
            throw new InvalidInputException("User is not referrer");
        }
        if(referralVerification.getRetryCount()==maxRetries){
            referralVerification.setStatus(VerificationStatus.DISPUTED);
            referrerProfile.setDisputeCount(referrerProfile.getDisputeCount()+1);
            referralVerificationDAO.update(referralVerification);
            userProfileDAO.updateUserProfile(referrerProfile);
            SendMessageRequest sendMessageRequest = SendMessageRequest.builder()
                    .queueUrl(dlqURL)
                    .messageBody(referralVerificationRequest.getApplicationId())
                    .build();

            sqsClient.sendMessage(sendMessageRequest);

            return ;
        }
        if(referrerProfile.getCreditScore()>=1){
            referrerProfile.setCreditScore(referrerProfile.getCreditScore()-1);
            referrerProfile.setSuccessfulReferrals(referrerProfile.getSuccessfulReferrals()+1);
            referralVerification.setStatus(VerificationStatus.VERIFIED);
            userProfileDAO.updateUserProfile(referrerProfile);
            referralVerificationDAO.update(referralVerification);
            return ;
        }

        referralVerification.setRetryCount(referralVerification.getRetryCount()+1);
        referralVerificationDAO.update(referralVerification);
        Instant now = Instant.now();
        String payload=createPayload("RETRY", referralVerificationRequest.getApplicationId(), referralVerificationRequest.getReferrerId());
        Instant retryTriggerTime = now.plus(7, ChronoUnit.DAYS);
        scheduleEvent("retry-" + now.toEpochMilli(), retryTriggerTime, payload);
    }


    public void createVerification(String applicationId, String referrerId) {
        ReferralVerification verification = ReferralVerification.builder()
                .applicationId(applicationId)
                .referrerId(referrerId)
                .status(ReferralVerification.VerificationStatus.PENDING_2FA)
                .creationTimestamp(System.currentTimeMillis())
                .retryCount(0)
                .build();
        referralVerificationDAO.create(verification);
        String payload = createPayload("VERIFICATION", applicationId, referrerId);
        Instant triggerTime = Instant.now().plus(3, ChronoUnit.HOURS);
        scheduleEvent(applicationId, triggerTime, payload);
    }

    public void handleVerificationResponse(String applicationId, boolean isVerified) {
    ReferralVerification verification = referralVerificationDAO.fetch(applicationId)
            .orElseThrow(() -> new InvalidInputException("Verification not found"));
    UserProfile referrer = userProfileDAO.getUserProfile(verification.getReferrerId())
            .orElseThrow(() -> new InvalidInputException("Referrer not found"));
    if (isVerified) {
        verification.setStatus(ReferralVerification.VerificationStatus.VERIFIED);
        referrer.setCreditScore(referrer.getCreditScore() + 0.35);
        referrer.setSuccessfulReferrals(referrer.getSuccessfulReferrals() + 1);
    } else {
        verification.setStatus(ReferralVerification.VerificationStatus.DISPUTED);
        referrer.setDisputeCount(referrer.getDisputeCount() + 1);
    }
    userProfileDAO.updateUserProfile(referrer);
    referralVerificationDAO.update(verification);
}
    


}

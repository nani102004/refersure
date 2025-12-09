package com.webapp.refermart.constant;

import com.webapp.refermart.model.ActionType;
import com.webapp.refermart.model.NotificationType;
import com.webapp.refermart.model.ddb.NotificationAction;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NotificationConstants {

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class ReferrerCandidateAssigned {
        public static final NotificationType TYPE = NotificationType.INFO;
        public static final String TITLE = "A New Candidate Has Been Assigned to You";
        public static final String MESSAGE = "%s has just been added to your dashboard. Please take a moment to review their profile at your convenience.";
        public static final String REDIRECT_URL = "https://yourapp.com/dashboard/referrals/%s"; //TODO: change URL to actual url
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class CandidateReferred {
        public static final NotificationType TYPE = NotificationType.SUCCESS;
        public static final String TITLE = "You’ve Been Referred!";
        public static final String MESSAGE = "Your profile has been successfully referred to %s. Kindly check your email for further details.";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class CandidateVerifyReferral {
        public static final NotificationType TYPE = NotificationType.ACTION_REQUIRED;
        public static final String TITLE = "Please Confirm: Did You Receive a Referral from %s?";
        public static final String MESSAGE = """
            You’ve been marked as referred by a referrer for a role at %s.
            To help us ensure accuracy, we kindly ask you to confirm whether this referral is genuine.
            """;
        public static final List<ContextKey> REQUIRED_CONTEXT_KEYS = List.of(
            ContextKey.APPLICATION_ID,
            ContextKey.CANDIDATE_ID
        );
        public static final List<NotificationAction> ACTIONS = List.of(
            NotificationAction.builder()
                .label("Yes, I was referred")
                .value("referral_confirmed")
                .actionType(ActionType.API)
                .actionPayload("%s/verification/verify?token=%s")
                .build(),
            NotificationAction.builder()
                .label("No, I wasn't referred")
                .value("referral_fake")
                .actionType(ActionType.API)
                .actionPayload("%s/verification/verify?token=%s")
                .build()
        );
    }

}

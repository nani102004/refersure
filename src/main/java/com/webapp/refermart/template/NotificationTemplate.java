package com.webapp.refermart.template;

import com.webapp.refermart.constant.ContextKey;
import com.webapp.refermart.constant.NotificationConstants;
import com.webapp.refermart.model.NotificationType;
import com.webapp.refermart.model.ddb.NotificationAction;
import lombok.Getter;

import java.util.Collections;
import java.util.List;

@Getter
public enum NotificationTemplate {

    REFERRER_CANDIDATE_ASSIGNED(
        NotificationConstants.ReferrerCandidateAssigned.TYPE,
        NotificationConstants.ReferrerCandidateAssigned.TITLE,
        NotificationConstants.ReferrerCandidateAssigned.MESSAGE,
        NotificationConstants.ReferrerCandidateAssigned.REDIRECT_URL,
        null,
        null
    ),

    CANDIDATE_REFERRED(
        NotificationConstants.CandidateReferred.TYPE,
        NotificationConstants.CandidateReferred.TITLE,
        NotificationConstants.CandidateReferred.MESSAGE,
        null,
        null,
        null
    ),

    CANDIDATE_VERIFY_REFERRAL(
        NotificationConstants.CandidateVerifyReferral.TYPE,
        NotificationConstants.CandidateVerifyReferral.TITLE,
        NotificationConstants.CandidateVerifyReferral.MESSAGE,
        null,
        NotificationConstants.CandidateVerifyReferral.ACTIONS,
        NotificationConstants.CandidateVerifyReferral.REQUIRED_CONTEXT_KEYS
    );

    private final NotificationType type;
    private final String title;
    private final String message;
    private final String redirectUrl;
    private final List<NotificationAction> actions;
    private final List<ContextKey> requiredContextKeys;

    NotificationTemplate(NotificationType type,
                         String title,
                         String message,
                         String redirectUrl,
                         List<NotificationAction> actions,
                         List<ContextKey> requiredContextKeys) {
        this.type = type;
        this.title = title;
        this.message = message;
        this.redirectUrl = redirectUrl;
        this.actions = actions == null ? Collections.emptyList() : actions;
        this.requiredContextKeys = requiredContextKeys == null ? Collections.emptyList() : requiredContextKeys;
    }
}

package com.webapp.refermart.template;

import com.webapp.refermart.constant.EmailConstants;
import lombok.Getter;
import software.amazon.awssdk.services.ses.model.MessageTag;

import java.util.List;

@Getter
public enum EmailTemplate {

    OTP_EMAIL_TEMPLATE(EmailConstants.OtpEmailConstants.SUBJECT, EmailConstants.OtpEmailConstants.BODY_TEXT,
            EmailConstants.OtpEmailConstants.BODY_HTML, EmailConstants.OtpEmailConstants.MESSAGE_TAGS),
    REFERRAL_EMAIL_TEMPLATE(EmailConstants.ReferralEmailConstants.SUBJECT, EmailConstants.ReferralEmailConstants.BODY_TEXT,
            EmailConstants.ReferralEmailConstants.BODY_HTML, EmailConstants.ReferralEmailConstants.MESSAGE_TAGS),
    FEEDBACK_EMAIL_TEMPLATE(EmailConstants.FeedbackEmailConstants.SUBJECT, EmailConstants.FeedbackEmailConstants.BODY_TEXT,
            EmailConstants.FeedbackEmailConstants.BODY_HTML, EmailConstants.FeedbackEmailConstants.MESSAGE_TAGS
    ),
    REFERRAL_PAYOUT_EMAIL_TEMPLATE(EmailConstants.CashbackVerificationEmailConstants.SUBJECT, EmailConstants.CashbackVerificationEmailConstants.BODY_TEXT,
            EmailConstants.CashbackVerificationEmailConstants.BODY_HTML, EmailConstants.CashbackVerificationEmailConstants.MESSAGE_TAGS
    );

    private final String subject;
    private final String bodyText;
    private final String bodyHtml;
    private final List<MessageTag> tags;

    EmailTemplate(final String subject, final String bodyText, final String bodyHtml, final List<MessageTag> tags) {
        this.subject = subject;
        this.bodyText = bodyText;
        this.bodyHtml = bodyHtml;
        this.tags = tags;
    }

}
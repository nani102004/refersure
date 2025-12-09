package com.webapp.refermart.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.services.ses.model.MessageTag;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EmailConstants {

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class OtpEmailConstants {
        public static final String SUBJECT = "[ReferSure] Your OTP Code";
        public static final String BODY_TEXT = "Your OTP code is: %s";
        public static final String BODY_HTML = "<html><head></head><body><h3>Your OTP code is: %s </h3></body></html>";
        public static final List<MessageTag> MESSAGE_TAGS = List.of(
                MessageTag.builder()
                        .name("EMAIL_CATEGORY")
                        .value("OTP")
                        .build()
        );
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class ReferralEmailConstants {
        public static final String SUBJECT = "[Refermart] You’ve been referred to a job opportunity";

        public static final String BODY_TEXT = """
            Hello %s,
            
            You have been referred to a job opportunity at %s.
            You can view the job details here: %s
            
            Best regards,
            The Refermart Team
            """;

        public static final String BODY_HTML = """
            <html><head></head><body>
                <p>Hello %s,</p>
                <p>You have been referred to a job opportunity at <strong>%s</strong>.</p>
                <p>You can view the job details here: <a href="%s">Job Link</a></p>
                <p>Best regards,<br>The Refermart Team</p>
            </body></html>
            """;

        public static final List<MessageTag> MESSAGE_TAGS = List.of(
                MessageTag.builder()
                        .name("EMAIL_CATEGORY")
                        .value("REFERRAL")
                        .build()
        );
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class ReferralVerificationEmailConstants {
        public static final String SUBJECT = "[ReferSure] Please verify your referral";
        public static final String BODY_TEXT = """
        Hello %s,

        You have been referred to a job at %s.
        Please verify if you have received the referral.

        If YES, click here: %s
        If NO, click here: %s

        This link will expire in 48 hours.

        Best regards,
        The ReferSure Team
        """;
        public static final String BODY_HTML = """
        <html><head></head><body>
            <p>Hello %s,</p>
            <p>You have been referred to a job at <strong>%s</strong>.</p>
            <p>Please verify if you have received the referral.</p>
            <p>
                <a href="%s" style="color:green;font-weight:bold;">YES, I received the referral</a><br>
                <a href="%s" style="color:red;font-weight:bold;">NO, I did NOT receive the referral</a>
            </p>
            <p>This link will expire in 48 hours.</p>
            <p>Best regards,<br>The ReferSure Team</p>
        </body></html>
        """;
        public static final List<MessageTag> MESSAGE_TAGS = List.of(
                MessageTag.builder()
                        .name("EMAIL_CATEGORY")
                        .value("VERIFICATION")
                        .build()
        );
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FeedbackEmailConstants {
        public static final String SUBJECT = "[ReferSure] User Feedback Notification";

        public static final String BODY_TEXT = """
        User Feedback Notification

        User Details:
        - UserId: %s
        - From Email: %s
        - User Role: %s

        Feedback:
        %s
        """;

        public static final String BODY_HTML = """
        <html><head></head><body>
            <h2>User Feedback Notification</h2>
            <h3>User Details</h3>
            <ul>
                <li><b>UserId:</b> %s</li>
                <li><b>From Email:</b> %s</li>
                <li><b>User Role:</b> %s</li>
            </ul>
            <h3>Feedback</h3>
            <p>%s</p>
        </body></html>
        """;

        public static final List<MessageTag> MESSAGE_TAGS = List.of(
                MessageTag.builder()
                        .name("EMAIL_CATEGORY")
                        .value("FEEDBACK")
                        .build()
        );
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class CashbackVerificationEmailConstants {
        public static final String SUBJECT = "[ReferSure] Verify Your Cashback";

        public static final String BODY_TEXT = """
        Hello %s,

        You have a cashback pending verification.

        Please log in using the link below to verify. The link expires in 1 hour and should not be shared.

        Login Link:
        %s

        Thank you for being part of our community.

        Contact support if you need help.
        """;

        public static final String BODY_HTML = """
        <html><head></head><body>
            <h2>Verify Your Cashback</h2>
            <p>Hello %s,</p>
            <p>You have a cashback pending verification.</p>
            <p>Please log in using the link below to verify your cashback.</p>
            <p><a href="%s">%s</a></p>
            <p>The link expires in 5 days. Do not share it.</p>
            <p>Thank you for being with us.</p>
            <p>Contact support for assistance.</p>
        </body></html>
        """;

        public static final List<MessageTag> MESSAGE_TAGS = List.of(
                MessageTag.builder()
                        .name("EMAIL_CATEGORY")
                        .value("CASHBACK_VERIFICATION")
                        .build()
        );
    }
}
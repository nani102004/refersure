package com.webapp.refermart.service;

import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.*;

import java.util.List;

@Service
public class EmailService {

    private final SesClient sesClient;

    public EmailService(SesClient sesClient) {
        this.sesClient = sesClient;
    }

    public void sendEmail(final String toEmail,
                          final String fromEmail,
                          final String subject,
                          final String bodyText,
                          final String bodyHtml,
                          final List<MessageTag> tags) {

        sendEmail(toEmail, fromEmail, subject, bodyText, bodyHtml, tags, List.of(fromEmail));
    }

    public void sendEmail(final String toEmail,
                          final String fromEmail,
                          final String subject,
                          final String bodyText,
                          final String bodyHtml,
                          final List<MessageTag> tags,
                          final List<String> replyToAddresses) {

        final Body messageBody = Body.builder()
            .text(Content.builder().data(bodyText).build())
            .html(Content.builder().data(bodyHtml).build())
            .build();

        sendEmail(toEmail, fromEmail, subject, messageBody, tags, replyToAddresses);
    }

    public void sendEmail(final String toEmail,
                          final String fromEmail,
                          final String subject,
                          final Body body,
                          final List<MessageTag> tags,
                          final List<String> replyToAddresses) {

        final SendEmailRequest emailRequest = SendEmailRequest.builder()
                .destination(Destination.builder().toAddresses(toEmail).build())
                .message(Message.builder()
                        .subject(Content.builder().data(subject).build())
                        .body(body)
                        .build())
                .source(fromEmail)
            .replyToAddresses(replyToAddresses)
            .tags(tags)
                .build();

        sendEmail(emailRequest);
    }

    public void sendEmail(final SendEmailRequest emailRequest) {
        sesClient.sendEmail(emailRequest);
    }

}


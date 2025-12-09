package com.webapp.refermart;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class ResumeParsingTriggerHandler implements RequestHandler<SQSEvent, Void> {

    private static final HttpClient httpClient = HttpClient.newHttpClient();

    @Override
    public Void handleRequest(SQSEvent sqsEvent, Context context) {
        for (SQSMessage msg : sqsEvent.getRecords()) {
            processMessage(msg, context);
        }
        context.getLogger().log("done");
        return null;
    }

    private void processMessage(SQSMessage msg, Context context) {
        try {
            String apiUrl = System.getenv("API_URL");

            if (apiUrl == null) {
                throw new IllegalStateException("Missing API_URL environment variable");
            }

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(msg.getBody(), StandardCharsets.UTF_8))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            context.getLogger().log("Status code: " + response.statusCode() + "\n");
            context.getLogger().log("Response body: " + response.body() + "\n");

        } catch (Exception e) {
            context.getLogger().log("Failed to call API: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}

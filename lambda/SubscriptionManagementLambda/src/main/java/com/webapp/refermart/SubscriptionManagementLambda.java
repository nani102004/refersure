package com.webapp.refermart;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

public class SubscriptionManagementLambda implements RequestHandler<Map<String, Object>, String> {

    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static String getRequiredEnv(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: " + key);
        }
        return value;
    }

    @Override
    public String handleRequest(Map<String, Object> event, Context context) {
        try {
            context.getLogger().log("Received event: " + objectMapper.writeValueAsString(event));
        } catch (Exception ignored) {}

        JsonNode details = objectMapper.convertValue(event, JsonNode.class);

        if (!details.has("eventType")) {
            context.getLogger().log("Missing eventType in event payload.");
            return "Invalid event payload: missing eventType.";
        }

        String eventType = details.get("eventType").asText();
        String apiUrlToCall;
        String requestBodyJson = "{}";

        try {
            if ("PLAN_REFRESH".equals(eventType)) {
                apiUrlToCall = getRequiredEnv("PLAN_REFRESH_API_URL");
                if (details.has("userId") && details.has("subscriptionId")) {
                    requestBodyJson = objectMapper.createObjectNode()
                            .put("userId", details.get("userId").asText())
                            .put("subscriptionId", details.get("subscriptionId").asText())
                            .toString();
                } else {
                    context.getLogger().log("Missing userId or subscriptionId in event detail.");
                    return "Invalid event payload for PLAN_REFRESH.";
                }
            } else {
                context.getLogger().log("Unknown eventType: " + eventType);
                return "No action taken.";
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrlToCall))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBodyJson))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            context.getLogger().log("API called: " + apiUrlToCall + " | Status: " + response.statusCode());
            return "API call successful. Response code: " + response.statusCode();

        } catch (Exception e) {
            context.getLogger().log("API call failed: " + e.getMessage());
            return "API call failed.";
        }
    }
}
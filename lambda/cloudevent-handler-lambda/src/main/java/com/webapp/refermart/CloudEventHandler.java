package com.webapp.refermart;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

public class CloudEventHandler implements RequestHandler<Map<String, Object>, String> {

    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static String getRequiredEnv(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: " + key);
        }
        return value;
    }

    @Override
    public String handleRequest(Map<String, Object> event, Context context) {
        //TODO: Implement auth functionality for the api with the role internal

        try {
            context.getLogger().log("Received event: " + objectMapper.writeValueAsString(event));
        } catch (JsonProcessingException ignored) {
        }

        JsonNode details = objectMapper.convertValue(event, JsonNode.class);

        if (!details.has("eventType")) {
            context.getLogger().log("Missing eventType in event payload.");
            return "Invalid event payload: missing eventType.";
        }

        String eventType = details.get("eventType").asText();
        String apiUrlToCall;
        String requestBodyJson = "{}";

        try {
            apiUrlToCall = getRequiredEnv(eventType + "_API_URL");
        } catch (IllegalStateException e) {
            context.getLogger().log("Environment variable error: " + e.getMessage());
            return "Missing configuration for " + eventType + " API.";
        }

        switch (eventType) {
            case "ASSIGNMENT_CRON":
                break;

            case "SLA_BREACHED":
                if (details.has("applicationId") && details.has("triggerStatus")) {
                    try {
                        requestBodyJson = objectMapper.writeValueAsString(
                            objectMapper.createObjectNode()
                                .put("applicationId", details.get("applicationId").asText())
                                .put("status", details.get("triggerStatus").asText())
                        );
                    } catch (Exception e) {
                        context.getLogger().log("Error creating request body: " + e.getMessage());
                    }
                } else {
                    context.getLogger().log("Missing applicationId or triggerStatus in event detail.");
                    return "Invalid event payload for SLA_BREACHED.";
                }
                break;

            case "MARKETPLACE_ASSIGNED_EXPIRY":
                if (details.has("marketplaceListingId") && details.has("applicationId")) {
                    try {
                        requestBodyJson = objectMapper.writeValueAsString(
                            objectMapper.createObjectNode()
                                .put("marketplaceListingId", details.get("marketplaceListingId").asText())
                                .put("applicationId", details.get("applicationId").asText())
                        );
                    } catch (Exception e) {
                        context.getLogger().log("Error creating request body: " + e.getMessage());
                    }
                } else {
                    context.getLogger().log("Missing applicationId or marketplaceListingId in event detail.");
                    return "Invalid event payload for MARKETPLACE_ASSIGNED_EXPIRY.";
                }
                break;
            
            case "VERIFICATION":
            case "RETRY":
                if (details.has("applicationId") && details.has("referrerId")) {
                    try {
                        requestBodyJson = objectMapper.writeValueAsString(
                            objectMapper.createObjectNode()
                                .put("applicationId", details.get("applicationId").asText())
                                .put("referrerId", details.get("referrerId").asText())
                        );
                    } catch (Exception e) {
                        context.getLogger().log("Error creating request body: " + e.getMessage());
                    }
                } else {
                    context.getLogger().log("Missing applicationId or referrerId in event detail.");
                    return "Invalid event payload for " + eventType + ".";
                }
                break;
            case "INVESTIGATION":
                requestBodyJson = "{}";
                break;


            default:
                context.getLogger().log("Unknown trigger type: " + eventType);
                return "No action taken.";
        }

        try {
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

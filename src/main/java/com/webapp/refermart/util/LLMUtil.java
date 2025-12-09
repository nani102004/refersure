package com.webapp.refermart.util;

import com.google.genai.Client;
import com.google.genai.types.File;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.UploadFileConfig;
import com.webapp.refermart.exception.ServiceException;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class LLMUtil {

    public static String getCleanedJsonFromLLMResponse(final GenerateContentResponse generateContent) {
        String rawText = generateContent
            .candidates()
            .orElseThrow(() -> new ServiceException("Gemini response error: missing candidates", "We couldn't get a response from the LLM"))
            .stream()
            .findFirst()
            .orElseThrow(() -> new ServiceException("Gemini response error: candidates list is empty", "We couldn't get a response from the LLM"))
            .content()
            .orElseThrow(() -> new ServiceException("Gemini response error: missing content", "We couldn't get a response from the LLM"
            ))
            .parts()
            .orElseThrow(() -> new ServiceException("Gemini response error: missing parts", "We couldn't get a response from the LLM"
            ))
            .stream()
            .findFirst()
            .orElseThrow(() -> new ServiceException("Gemini response error: parts list is empty", "We couldn't get a response from the LLM"
            ))
            .text()
            .orElseThrow(() -> new ServiceException("Gemini response error: missing text", "We couldn't get a response from the LLM"
            ));

        return rawText.replaceAll("(?s)```json\\s*", "").replaceAll("```", "").trim();
    }

    public static String[] uploadFile(Client client, byte[] fileBytes, UploadFileConfig uploadFileConfig) {
        File file = client.files.upload(
            fileBytes,
            uploadFileConfig
        );

        if (file.uri().isEmpty() || file.mimeType().isEmpty()) {
            throw new ServiceException("Uploaded file is missing URI or MIME type.");
        }

        return new String[]{
            file.uri().get(),
            file.mimeType().get()
        };
    }

    public static List<String> extractStringList(Object obj) {
        if (obj instanceof List<?> rawList) {
            if (rawList.stream().allMatch(item -> item instanceof String)) {
                return rawList.stream().map(item -> (String) item).collect(Collectors.toList());
            }
        }
        return Collections.emptyList();
    }

}


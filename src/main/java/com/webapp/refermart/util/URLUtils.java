package com.webapp.refermart.util;

import com.webapp.refermart.exception.ServiceException;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.stream.Collectors;

public final class URLUtils {
    public static String normalizeUrl(String url) {
        try {
            URI uri = new URI(url.trim());
            String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase() : "https";
            String host = uri.getHost() != null ? uri.getHost().toLowerCase() : "";
            if (host.startsWith("www.")) {
                host = host.substring(4);
            }
            int port = uri.getPort();
            if ((scheme.equals("http") && port == 80) || (scheme.equals("https") && port == 443)) {
                port = -1;
            }
            if (scheme.equals("http")) {
                scheme = "https";
            }
            String path = uri.getPath() != null ? uri.getPath().replaceAll("/+$", "") : "";
            Map<String, List<String>> queryParams = getQueryParams(uri.getRawQuery());
            List<String> blacklist = Arrays.asList(
                "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content",
                "fbclid", "gclid", "ref", "referrer", "affid");

            String query = queryParams.entrySet().stream()
                .filter(entry -> !blacklist.contains(entry.getKey().toLowerCase()))
                .sorted(Map.Entry.comparingByKey())
                .flatMap(entry -> entry.getValue().stream().map(v -> entry.getKey() + "=" + v))
                .collect(Collectors.joining("&"));

            URI normalizedUri = new URI(
                scheme,
                null,
                host,
                port,
                path.isEmpty() ? "/" : path,
                query.isEmpty() ? null : query,
                null
            );

            return normalizedUri.toString();

        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid URL: " + url, e);
        }
    }

    public static Map<String, List<String>> getQueryParams(String query) {
        Map<String, List<String>> queryPairs = new HashMap<>();
        if (query == null || query.isEmpty()) return queryPairs;

        for (String pair : query.split("&")) {
            int idx = pair.indexOf("=");
            try {
                String key = idx > 0 ? URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8) : pair;
                String value = idx > 0 && pair.length() > idx + 1
                    ? URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8)
                    : "";

                queryPairs.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
            } catch (Exception e) {
                System.err.println("Error parsing query parameter: " + pair);
            }
        }

        return queryPairs;
    }

    public static String generateUrlHash(String url) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(url.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new ServiceException("Hash algorithm not available", e);
        }
    }
}

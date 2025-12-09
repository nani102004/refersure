package com.webapp.refermart.listener;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

import static com.webapp.refermart.constant.EndpointConstants.CANDIDATE_REGISTRATION_PATH;
import static com.webapp.refermart.constant.EndpointConstants.REFERRED_REGISTRATION_PATH;
import static com.webapp.refermart.constant.SecurityConstants.CANDIDATE_ENDPOINT_PREFIX;
import static com.webapp.refermart.constant.SecurityConstants.REFERRER_ENDPOINT_PREFIX;

@Component
public class OAuthAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(final HttpServletRequest request, final HttpServletResponse response,
                       final AccessDeniedException accessDeniedException) throws IOException {
        final Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            final String requestURI = request.getRequestURI();
            if (requestURI.startsWith(CANDIDATE_ENDPOINT_PREFIX)) {
                response.sendRedirect(CANDIDATE_REGISTRATION_PATH);
            } else if (requestURI.startsWith(REFERRER_ENDPOINT_PREFIX)) {
                response.sendRedirect(REFERRED_REGISTRATION_PATH);
            }
        }
    }
}

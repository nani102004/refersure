package com.webapp.refermart.context;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

public class UserContextProvider {

    public static String getUserIdOrException() {
        return getUserId().orElseThrow(() ->
                new IllegalStateException("No authenticated user found in the security context"));
    }

    public static Optional<String> getUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails)) {
            return Optional.empty();
        }
        final UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return Optional.ofNullable(userDetails.getUsername());
    }
}

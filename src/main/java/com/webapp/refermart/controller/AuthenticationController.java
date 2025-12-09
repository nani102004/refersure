package com.webapp.refermart.controller;

import com.webapp.refermart.constant.CookieConstants;
import com.webapp.refermart.constant.OAuthProvider;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.model.UserRole;
import com.webapp.refermart.service.AuthenticationService;
import com.webapp.refermart.util.CookieUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static com.webapp.refermart.constant.CookieConstants.REFRESH_TOKEN_COOKIE_NAME;
import static com.webapp.refermart.constant.CookieConstants.ROLE_COOKIE_NAME;
import static com.webapp.refermart.constant.EndpointConstants.FORWARD_SLASH;
import static com.webapp.refermart.constant.SecurityConstants.AUTH_ENDPOINT_PREFIX;

@RestController
@RequestMapping(AUTH_ENDPOINT_PREFIX)
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @Autowired
    public AuthenticationController(final AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @GetMapping("/login/{providerId}")
    public void loginGoogle(@RequestParam(name = "role", required = false) final String role,
                            @PathVariable final String providerId,
                            final HttpServletResponse response) throws IOException {

        if (OAuthProvider.fromRegistrationId(providerId) == null) {
            throw new InvalidInputException("Invalid provider passed - " + providerId);
        }
        setRoleInCookie(role, response);
        response.sendRedirect("/oauth2/authorization/" + providerId);
    }


    @GetMapping("/handle/refresh")
    public void refreshToken(final HttpServletRequest request,
                             final HttpServletResponse response) throws IOException {
        final String refreshToken = CookieUtil.getCookieValueFromRequest(request, REFRESH_TOKEN_COOKIE_NAME);
        Pair<Cookie, Cookie> accessAndRefreshTokenCookiePair;
        try {
            accessAndRefreshTokenCookiePair = authenticationService.refreshToken(refreshToken);
        } catch (final InvalidInputException ex) {
            logout(request, response);
            return;
        }
        response.addCookie(accessAndRefreshTokenCookiePair.getLeft());
        response.addCookie(accessAndRefreshTokenCookiePair.getRight());
    }

    @GetMapping("/handle/logout")
    public void logout(final HttpServletRequest request,
                       final HttpServletResponse response) throws IOException {
        final String refreshToken = CookieUtil.getCookieValueFromRequest(request, REFRESH_TOKEN_COOKIE_NAME);
        authenticationService.logout(refreshToken);
        CookieUtil.deleteCookies(request, response, CookieConstants.TOKEN_COOKIES_NAME_PATH_MAP);
        //TODO: call logout end-point (which will have the actual login page path)
//        response.sendRedirect("/auth");
    }

    private void setRoleInCookie(final String role, final HttpServletResponse response) {
        if (!isValidRole(role)) {
            return;
        }
        final Cookie roleCookie = new Cookie(ROLE_COOKIE_NAME, role);
        roleCookie.setHttpOnly(true);
//        roleCookie.setSecure(true);
        roleCookie.setPath(FORWARD_SLASH);
        roleCookie.setMaxAge((int) TimeUnit.MINUTES.toSeconds(1));
        response.addCookie(roleCookie);
    }

    private static boolean isValidRole(final String role) {
        return EnumUtils.getEnum(UserRole.class, role) != null;
    }

}

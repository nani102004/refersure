package com.webapp.refermart.service;

import com.webapp.refermart.constant.CookieConstants;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.model.ddb.RefreshToken;
import com.webapp.refermart.model.ddb.UserProfile;
import jakarta.servlet.http.Cookie;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static com.webapp.refermart.constant.EndpointConstants.AUTH_HANDLER_PATH;
import static com.webapp.refermart.constant.EndpointConstants.FORWARD_SLASH;
import static com.webapp.refermart.constant.JwtConstants.ACCESS_TOKEN_TIMEOUT_SECONDS;
import static com.webapp.refermart.constant.JwtConstants.REFRESH_TOKEN_TIMEOUT_SECONDS;

@Slf4j
@Service
public class AuthenticationService {

    private final JwtService jwtService;
    private final UserProfileService userProfileService;
    private final RefreshTokenService refreshTokenService;

    @Autowired
    public AuthenticationService(final JwtService jwtService,
                                 final UserProfileService userProfileService,
                                 final RefreshTokenService refreshTokenService) {
        this.jwtService = jwtService;
        this.userProfileService = userProfileService;
        this.refreshTokenService = refreshTokenService;
    }

    public Pair<Cookie, Cookie> refreshToken(final String refreshToken) {
        final boolean validRefreshToken = isValidRefreshToken(refreshToken);
        if (!validRefreshToken) {
            throw new InvalidInputException("Invalid refresh token passed");
        }
        final String userId = jwtService.extractUserId(refreshToken);
        final UserProfile userProfile = userProfileService.getUserProfile(userId)
                .orElseThrow(() -> new InvalidInputException("Invalid userId present in refreshToken - " + userId));

        refreshTokenService.invalidateRefreshToken(refreshToken);
        final Cookie accessTokenCookie = createAccessTokenCookie(userProfile);
        final Cookie refreshTokenCookie = createRefreshTokenCookieAndSaveInRepository(userProfile);
        return new ImmutablePair<>(accessTokenCookie, refreshTokenCookie);
    }

    public void logout(final String refreshToken) {
        refreshTokenService.invalidateRefreshToken(refreshToken);
    }

    private boolean isValidRefreshToken(final String refreshToken) {
        if (!jwtService.validateToken(refreshToken)) {
            log.error("Refresh token not valid");
            return false;
        }
        final String userId = jwtService.extractUserId(refreshToken);
        final Optional<RefreshToken> refreshTokenOptional = refreshTokenService.getRefreshToken(refreshToken);

        return refreshTokenOptional.filter(token -> token.getIsValid() &&
                StringUtils.equals(userId, token.getUserId())).isPresent();
    }

    public Cookie createAccessTokenCookie(final UserProfile userProfile) {
        final String accessToken = jwtService.generateAccessToken(userProfile.getUserId(), userProfile.getUserRoles());
        final Cookie accessTokenCookie = new Cookie(CookieConstants.ACCESS_TOKEN_COOKIE_NAME, accessToken);
        accessTokenCookie.setHttpOnly(true);
//        accessTokenCookie.setSecure(true);
        accessTokenCookie.setPath(FORWARD_SLASH);
        accessTokenCookie.setMaxAge((int) ACCESS_TOKEN_TIMEOUT_SECONDS);
        return accessTokenCookie;
    }

    public Cookie createRefreshTokenCookieAndSaveInRepository(final UserProfile userProfile) {
        final String refreshToken = jwtService.generateRefreshToken(userProfile.getUserId());
        refreshTokenService.createRefreshToken(refreshToken, userProfile.getUserId());
        final Cookie refreshTokenCookie = new Cookie(CookieConstants.REFRESH_TOKEN_COOKIE_NAME, refreshToken);
        refreshTokenCookie.setHttpOnly(true);
//        refreshTokenCookie.setSecure(true);
        refreshTokenCookie.setPath(AUTH_HANDLER_PATH);
        refreshTokenCookie.setMaxAge((int) REFRESH_TOKEN_TIMEOUT_SECONDS);
        return refreshTokenCookie;
    }
}

package com.webapp.refermart.service;

import com.webapp.refermart.constant.JwtConstants;
import com.webapp.refermart.model.UserRole;
import com.webapp.refermart.util.AppCollectionUtils;
import io.jsonwebtoken.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static com.webapp.refermart.constant.JwtConstants.ROLE_CLAIM_KEY;

@Slf4j
@Service
public class JwtService {

    private final String jwtSecretKey;

    @Autowired
    public JwtService(final String jwtSecretKey) {
        this.jwtSecretKey = jwtSecretKey;
    }

    public String generateAccessToken(final String userId, final Set<UserRole> userRoles) {
        final List<String> roleNames = AppCollectionUtils.nullSafeImmutableSet(userRoles).stream()
                .map(UserRole::name)
                .toList();
        return generateToken(
                userId, new HashMap<>(Map.of(ROLE_CLAIM_KEY, roleNames)), JwtConstants.ACCESS_TOKEN_TIMEOUT_MILLIS);
    }

    public String generateRefreshToken(final String userId) {
        return generateToken(userId, new HashMap<>(), JwtConstants.REFRESH_TOKEN_TIMEOUT_MILLIS);
    }

    private String generateToken(final String subject, final Map<String, Object> claims, long tokenExpiry) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + tokenExpiry))
                .signWith(SignatureAlgorithm.HS256, jwtSecretKey)
                .compact();
    }

    public boolean validateToken(final String token) {
        if (StringUtils.isBlank(token)) {
            log.error("Empty JWT token passed");
            return false;
        }
        try {
            Jwts.parser().setSigningKey(jwtSecretKey).parseClaimsJws(token);
            return true;
        } catch (SignatureException | MalformedJwtException | ExpiredJwtException | UnsupportedJwtException |
                 IllegalArgumentException ex) {
            log.error("Exception in parsing JWT token", ex);
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public Set<UserRole> extractRoles(final String token) {
        final Claims claims = extractAllClaims(token);
        final List<String> roleNames = claims.get(ROLE_CLAIM_KEY, List.class);

        return AppCollectionUtils.nullSafeImmutableList(roleNames).stream()
                .map(UserRole::valueOf)
                .collect(Collectors.toSet());
    }

    public String extractUserId(final String token) {
        return extractAllClaims(token).getSubject();
    }

    private Claims extractAllClaims(final String token) {
        return Jwts.parser().setSigningKey(jwtSecretKey).parseClaimsJws(token).getBody();
    }
}

package com.webapp.refermart.service;

import com.webapp.refermart.dao.RefreshTokenDAO;
import com.webapp.refermart.model.ddb.RefreshToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RefreshTokenService {

    private final RefreshTokenDAO refreshTokenDAO;

    @Autowired
    public RefreshTokenService(final RefreshTokenDAO refreshTokenDAO) {
        this.refreshTokenDAO = refreshTokenDAO;
    }

    public void createRefreshToken(final String token, final String userId) {
        refreshTokenDAO.createRefreshToken(createNewRefreshToken(token, userId));
    }

    public Optional<RefreshToken> getRefreshToken(final String token) {
        return refreshTokenDAO.getRefreshToken(token);
    }

    public List<RefreshToken> getRefreshTokensByUserId(final String userId) {
        return refreshTokenDAO.getRefreshTokensByUserId(userId);
    }

    public void invalidateRefreshToken(final String token) {
        final RefreshToken invalidRefreshToken = createInvalidationToken(token);
        refreshTokenDAO.updateRefreshToken(invalidRefreshToken);
    }

    private static RefreshToken createNewRefreshToken(final String token, final String userId) {
        return RefreshToken.builder()
                .token(token)
                .userId(userId)
                .createdTimestamp(System.currentTimeMillis())
                .isValid(true)
                .build();
    }

    private static RefreshToken createInvalidationToken(final String token) {
        return RefreshToken.builder()
                .token(token)
                .isValid(false)
                .build();
    }

}

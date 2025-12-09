package com.webapp.refermart.dao;

import com.webapp.refermart.exception.exceptionResolver.ExceptionResolver;
import com.webapp.refermart.model.ddb.RefreshToken;
import com.webapp.refermart.tableMetadata.RefreshTokenMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.*;
import software.amazon.awssdk.services.dynamodb.model.DynamoDbException;

import java.util.*;

import static com.webapp.refermart.constant.BeanConstants.DYNAMO_DB_EXCEPTION_RESOLVER;

@Service
public class RefreshTokenDAO {

    private final DynamoDbTable<RefreshToken> refreshTokenTable;
    private final ExceptionResolver exceptionResolver;

    @Autowired
    public RefreshTokenDAO(
            @Qualifier(RefreshTokenMetadata.refreshTokenDynamoDBTableQualifier) final DynamoDbTable<RefreshToken> refreshTokenTable,
            @Qualifier(DYNAMO_DB_EXCEPTION_RESOLVER) final ExceptionResolver exceptionResolver) {
        this.refreshTokenTable = refreshTokenTable;
        this.exceptionResolver = exceptionResolver;
    }

    public void createRefreshToken(final RefreshToken refreshToken) {

        final PutItemEnhancedRequest<RefreshToken> request = PutItemEnhancedRequest.builder(RefreshToken.class)
                .item(refreshToken)
                .build();
        try {
            refreshTokenTable.putItem(request);
        } catch (final DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to create RefreshToken for token: %s ", refreshToken.getToken()), e);
        }
    }

    public Optional<RefreshToken> getRefreshToken(final String token) {
        try {
            return Optional.ofNullable(refreshTokenTable.getItem(getTokenKey(token)));
        } catch (final DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to get refresh token for token: %s ", token), e);
        }
    }

    public List<RefreshToken> getRefreshTokensByUserId(final String userId) {
        final Key key = Key.builder().partitionValue(userId).build();
        final QueryEnhancedRequest queryRequest = QueryEnhancedRequest.builder()
                .queryConditional(QueryConditional.keyEqualTo(key))
                .build();
        try {
            final Iterable<Page<RefreshToken>> pageIterable =
                    refreshTokenTable.index(RefreshTokenMetadata.userIdIndexName).query(queryRequest);
            if (pageIterable == null) {
                return Collections.emptyList();
            }

            final List<RefreshToken> allTokens = new ArrayList<>();
            for (Page<RefreshToken> page : pageIterable) {
                if (page != null && page.items() != null) {
                    page.items()
                            .stream()
                            .filter(Objects::nonNull)
                            .forEach(allTokens::add);
                }
            }
            return allTokens;
        } catch (final DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to get RefreshTokens for userId: %s ", userId), e);
        }
    }

    public void updateRefreshToken(final RefreshToken refreshToken) {

        final UpdateItemEnhancedRequest<RefreshToken> updateItemEnhancedRequest =
                UpdateItemEnhancedRequest.builder(RefreshToken.class)
                        .item(refreshToken)
                        .ignoreNullsMode(IgnoreNullsMode.SCALAR_ONLY)
                        .build();
        try {
            refreshTokenTable.updateItem(updateItemEnhancedRequest);
        } catch (final DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to update RefreshToken for token: %s ", refreshToken.getToken()), e);
        }
    }

    private static Key getTokenKey(final String token) {
        return Key.builder()
                .partitionValue(token)
                .build();
    }

}

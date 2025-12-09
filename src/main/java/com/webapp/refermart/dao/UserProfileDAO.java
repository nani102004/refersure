package com.webapp.refermart.dao;

import com.webapp.refermart.exception.exceptionResolver.ExceptionResolver;
import com.webapp.refermart.model.ddb.UserProfile;
import com.webapp.refermart.tableMetadata.UserProfileMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.*;
import software.amazon.awssdk.services.dynamodb.model.DynamoDbException;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import static com.webapp.refermart.constant.BeanConstants.DYNAMO_DB_EXCEPTION_RESOLVER;
import static com.webapp.refermart.tableMetadata.UserProfileMetadata.emailIdIndexName;
import static com.webapp.refermart.tableMetadata.UserProfileMetadata.phoneNumberIndexName;
import static com.webapp.refermart.util.AppCollectionUtils.getFirstItemFromCollection;

@Service
public class UserProfileDAO {

    private final DynamoDbTable<UserProfile> userProfileTable;
    private final ExceptionResolver exceptionResolver;
    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;

    @Autowired
    public UserProfileDAO(
        @Qualifier(UserProfileMetadata.userProfileDynamoDBTableQualifier) final DynamoDbTable<UserProfile> userProfileTable,
        @Qualifier(DYNAMO_DB_EXCEPTION_RESOLVER) final ExceptionResolver exceptionResolver, DynamoDbEnhancedClient dynamoDbEnhancedClient) {
        this.userProfileTable = userProfileTable;
        this.exceptionResolver = exceptionResolver;
        this.dynamoDbEnhancedClient = dynamoDbEnhancedClient;
    }

    public void createUserProfile(final UserProfile userProfile) {

        final PutItemEnhancedRequest<UserProfile> request = PutItemEnhancedRequest.builder(UserProfile.class)
                .item(userProfile)
                .build();
        try {
            userProfileTable.putItem(request);
        } catch (final DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to create UserProfile for userId: %s ", userProfile.getUserId()), e);
        }
    }

    public Optional<UserProfile> getUserProfile(final String userId) {
        try {
            return Optional.ofNullable(userProfileTable.getItem(getUserIdKey(userId)));
        } catch (final DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to get UserProfile for userId: %s ", userId), e);
        }
    }

    public Optional<UserProfile> getUserProfileFromEmail(final String emailId) {
        final Key key = Key.builder().partitionValue(emailId).build();
        final QueryEnhancedRequest queryRequest = QueryEnhancedRequest.builder()
                .queryConditional(QueryConditional.keyEqualTo(key))
                .build();
        try {
            final Iterable<Page<UserProfile>> pageIterable =
                    userProfileTable.index(emailIdIndexName).query(queryRequest);
            return Optional.ofNullable(pageIterable)
                    .map(Iterable::iterator)
                    .filter(Iterator::hasNext)
                    .map(Iterator::next)
                    .map(userProfilePage -> getFirstItemFromCollection(userProfilePage.items()));
        } catch (final DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to get UserProfile for emailId: %s ", emailId), e);
        }
    }

    public UserProfile updateUserProfile(final UserProfile userProfile) {

        final UpdateItemEnhancedRequest<UserProfile> updateItemEnhancedRequest =
                UpdateItemEnhancedRequest.builder(UserProfile.class)
                        .item(userProfile)
                        .ignoreNullsMode(IgnoreNullsMode.SCALAR_ONLY)
                        .build();
        try {
            return userProfileTable.updateItem(updateItemEnhancedRequest);
        } catch (final DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to update UserProfile for userId: %s ", userProfile.getUserId()), e);
        }
    }

    public void deleteUserProfile(final String userId) {
        try {
            userProfileTable.deleteItem(getUserIdKey(userId));
        } catch (final DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to delete UserProfile for userId: %s ", userId), e);
        }
    }

    private static Key getUserIdKey(final String userId) {
        return Key.builder()
                .partitionValue(userId)
                .build();
    }

    /**
     * Retrieves a list of UserProfile objects for the given list of user IDs using a batch get operation.
     * This method efficiently fetches multiple user profiles in a single request to DynamoDB,
     * reducing the number of network calls.
     *
     * @param userIds List of user IDs to fetch profiles for.
     * @return List of UserProfile objects corresponding to the provided user IDs.
     * Returns an empty list if the input list is null or empty.
     * @throws RuntimeException if the DynamoDB operation fails.
     */
    public List<UserProfile> getUserProfiles(List<String> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }

        try {
            ReadBatch.Builder<UserProfile> batchBuilder = ReadBatch.builder(UserProfile.class)
                .mappedTableResource(userProfileTable);

            for (String id : userIds) {
                batchBuilder.addGetItem(b -> b.key(getUserIdKey(id)));
            }

            ReadBatch batch = batchBuilder.build();

            BatchGetResultPageIterable resultPages = dynamoDbEnhancedClient.batchGetItem(b ->
                b.readBatches(batch)
            );

            return resultPages.resultsForTable(userProfileTable).stream().toList();
        } catch (DynamoDbException e) {
            throw exceptionResolver.resolveException(
                String.format("Failed to get UserProfiles for userIds: %s", userIds), e);
        }
    }

    public List<UserProfile> getUsersByCompanyId(String companyId) {
        QueryConditional queryConditional = QueryConditional.keyEqualTo(Key.builder().partitionValue(companyId).build());

        try {
            return userProfileTable.index(UserProfileMetadata.companyIdIndexName)
                .query(r -> r.queryConditional(queryConditional))
                .stream()
                .flatMap(page -> page.items().stream())
                .toList();
        } catch (DynamoDbException e) {
            throw exceptionResolver.resolveException(
                String.format("Failed to fetch users for companyId: %s", companyId), e);
        }
    }

    public Optional<UserProfile> getUserProfileFromPhoneNumber(final String phoneNumber) {
        final QueryEnhancedRequest queryRequest = QueryEnhancedRequest.builder()
            .queryConditional(QueryConditional.keyEqualTo(Key.builder().partitionValue(phoneNumber).build()))
            .build();
        try {
            final Iterable<Page<UserProfile>> pageIterable =
                userProfileTable.index(phoneNumberIndexName).query(queryRequest);

            return Optional.ofNullable(pageIterable)
                .map(Iterable::iterator)
                .filter(Iterator::hasNext)
                .map(Iterator::next)
                .map(page -> getFirstItemFromCollection(page.items()));

        } catch (final DynamoDbException e) {
            throw exceptionResolver.resolveException(
                String.format("Failed to get item for key: %s, index: %s, table: %s", phoneNumber, phoneNumberIndexName,
                    userProfileTable.tableName()), e);
        }
    }

}
package com.webapp.refermart.dao;

import com.webapp.refermart.exception.exceptionResolver.ExceptionResolver;
import software.amazon.awssdk.core.pagination.sync.SdkIterable;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.*;
import software.amazon.awssdk.services.dynamodb.model.DynamoDbException;

import java.util.*;

import static com.webapp.refermart.util.AppCollectionUtils.getFirstItemFromCollection;

public class DynamoDBStore<T> implements DBStore<T> {

    private final DynamoDbTable<T> dynamoDbTable;
    private final ExceptionResolver exceptionResolver;
    private final Class<T> clazz;
    private final DynamoDbEnhancedClient enhancedClient;

    public DynamoDBStore(final DynamoDbEnhancedClient enhancedClient,
                         final ExceptionResolver exceptionResolver,
                         final String tableName,
                         final Class<T> clazz) {
        this.clazz = clazz;
        this.exceptionResolver = exceptionResolver;
        this.enhancedClient = enhancedClient;
        this.dynamoDbTable = enhancedClient.table(tableName, TableSchema.fromBean(clazz));
    }

    public void create(final T item) {
        final PutItemEnhancedRequest<T> request = PutItemEnhancedRequest.builder(clazz)
                .item(item)
                .build();
        try {
            dynamoDbTable.putItem(request);
        } catch (final DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to create item in table: %s, item: %s", dynamoDbTable.tableName(),
                            item.toString()), e);
        }
    }

    public Optional<T> getItem(final String key) {
        try {
            return Optional.ofNullable(dynamoDbTable.getItem(getDDBKey(key)));
        } catch (final DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to get item for key: %s, table: %s", key, dynamoDbTable.tableName()), e);
        }
    }

    public T updateItem(final T item) {
        final UpdateItemEnhancedRequest<T> updateItemEnhancedRequest =
                UpdateItemEnhancedRequest.builder(clazz)
                        .item(item)
                        .ignoreNullsMode(IgnoreNullsMode.SCALAR_ONLY)
                        .build();
        try {
            return dynamoDbTable.updateItem(updateItemEnhancedRequest);
        } catch (final DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to update item in table: %s, item: %s", dynamoDbTable.tableName(),
                            item.toString()), e);
        }
    }

    public void deleteItem(final String key) {
        try {
            dynamoDbTable.deleteItem(getDDBKey(key));
        } catch (final DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to delete item for key: %s, table: %s", key, dynamoDbTable.tableName()), e);
        }
    }

    public Optional<T> getItemFromIndex(final String key, final String indexName) {
        final QueryEnhancedRequest queryRequest = QueryEnhancedRequest.builder()
                .queryConditional(QueryConditional.keyEqualTo(getDDBKey(key)))
                .build();
        try {
            final Iterable<Page<T>> pageIterable =
                    dynamoDbTable.index(indexName).query(queryRequest);

            return Optional.ofNullable(pageIterable)
                    .map(Iterable::iterator)
                    .filter(Iterator::hasNext)
                    .map(Iterator::next)
                    .map(page -> getFirstItemFromCollection(page.items()));

        } catch (final DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to get item for key: %s, index: %s, table: %s", key, indexName,
                            dynamoDbTable.tableName()), e);
        }
    }

    public List<T> getItemsFromIndex(final String key, final String indexName) {
        final QueryEnhancedRequest queryRequest = QueryEnhancedRequest.builder()
                .queryConditional(QueryConditional.keyEqualTo(getDDBKey(key)))
                .build();
        try {
            final Iterable<Page<T>> pageIterable = dynamoDbTable.index(indexName).query(queryRequest);
            if (pageIterable == null) {
                return Collections.emptyList();
            }

            final List<T> allItems = new ArrayList<>();
            for (Page<T> page : pageIterable) {
                if (page != null && page.items() != null) {
                    page.items()
                            .stream()
                            .filter(Objects::nonNull)
                            .forEach(allItems::add);
                }
            }
            return allItems;

        } catch (final DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to get items for key: %s, index: %s, table: %s", key, indexName,
                            dynamoDbTable.tableName()), e);
        }
    }

    private Key getDDBKey(final String key) {
        return Key.builder()
                .partitionValue(key)
                .build();
    }

    public List<T> queryByIndex(String indexName, QueryConditional queryConditional, Expression filterExpression) {
        try {
            SdkIterable<Page<T>> results = dynamoDbTable.index(indexName).query(r -> r
                .queryConditional(queryConditional)
                .filterExpression(filterExpression)
            );

            List<T> items = new ArrayList<>();
            results.forEach(page -> items.addAll(page.items()));
            return items;

        } catch (DynamoDbException e) {
            throw exceptionResolver.resolveException(
                String.format("Failed to query index: %s, table: %s", indexName, dynamoDbTable.tableName()), e);
        }
    }

    public List<T> scan(Expression filterExpression) {
        try {
            ScanEnhancedRequest scanRequest = ScanEnhancedRequest.builder()
                .filterExpression(filterExpression)
                .build();

            SdkIterable<Page<T>> results = dynamoDbTable.scan(scanRequest);

            List<T> items = new ArrayList<>();
            results.forEach(page -> items.addAll(page.items()));
            return items;

        } catch (DynamoDbException e) {
            throw exceptionResolver.resolveException(
                String.format("Failed to scan table: %s", dynamoDbTable.tableName()), e);
        }
    }

    public List<T> scanItems() {
        List<T> items = new ArrayList<>();
        for (Page<T> page : dynamoDbTable.scan()) {
            items.addAll(page.items());
        }
        return items;
    }

    public List<T> getItemsByKeys(List<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return Collections.emptyList();
        }

        try {
            ReadBatch.Builder<T> batchBuilder = ReadBatch.builder(clazz)
                .mappedTableResource(dynamoDbTable);

            for (String key : keys) {
                batchBuilder.addGetItem(b -> b.key(getDDBKey(key)));
            }

            ReadBatch batch = batchBuilder.build();

            BatchGetResultPageIterable resultPages = enhancedClient.batchGetItem(b ->
                b.readBatches(batch)
            );

            return resultPages.resultsForTable(dynamoDbTable).stream().toList();
        } catch (DynamoDbException e) {
            throw exceptionResolver.resolveException(
                String.format("Failed to get items for keys: %s", keys), e);
        }
    }

    public void updateItems(List<T> updatedItems) {
        if (updatedItems == null || updatedItems.isEmpty()) {
            return;
        }

        try {
            WriteBatch.Builder<T> batchBuilder = WriteBatch.builder(clazz)
                .mappedTableResource(dynamoDbTable);

            for (T item : updatedItems) {
                batchBuilder.addPutItem(item);
            }

            WriteBatch batch = batchBuilder.build();

            enhancedClient.batchWriteItem(b -> b.writeBatches(batch));
        } catch (DynamoDbException e) {
            throw exceptionResolver.resolveException("Failed to update items", e);
        }
    }

    public List<T> getItemsFromIndexWithSortKeyRange(
            String indexName,
            String partitionKey,
            long sortKeyCutoff,
            String sortKeyFieldName) {

        Key key = Key.builder()
                .partitionValue(partitionKey)
                .sortValue(sortKeyCutoff)
                .build();

        QueryConditional queryConditional = QueryConditional.sortGreaterThanOrEqualTo(k ->
                k.partitionValue(partitionKey).sortValue(sortKeyCutoff));

        try {
            SdkIterable<Page<T>> pages = dynamoDbTable.index(indexName).query(
                    QueryEnhancedRequest.builder()
                            .queryConditional(queryConditional)
                            .build()
            );

            List<T> items = new ArrayList<>();
            for (Page<T> page : pages) {
                if (page != null && page.items() != null) {
                    page.items().stream()
                            .filter(Objects::nonNull)
                            .forEach(items::add);
                }
            }
            return items;

        } catch (DynamoDbException e) {
            throw exceptionResolver.resolveException(
                    String.format("Failed to query index with sort key: %s, index: %s, table: %s",
                            sortKeyFieldName, indexName, dynamoDbTable.tableName()), e);
        }
    }

    @Override
    public Optional<T> getItem(final String partitionKey, final String sortKey) {
        try {
            Key key = Key.builder()
                    .partitionValue(partitionKey)
                    .sortValue(sortKey)
                    .build();
            return Optional.ofNullable(dynamoDbTable.getItem(r -> r.key(key)));
        } catch (DynamoDbException e) {
            String message = String.format(
                    "Failed to get item from table: %s, partitionKey: %s, sortKey: %s",
                    dynamoDbTable.tableName(), partitionKey, sortKey
            );
            throw exceptionResolver.resolveException(message,e);
        }
    }
}

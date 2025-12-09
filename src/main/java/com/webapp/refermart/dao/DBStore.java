package com.webapp.refermart.dao;

import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.List;
import java.util.Optional;

public interface DBStore<T> {

    void create(T item);

    Optional<T> getItem(String key);

    T updateItem(T item);

    void deleteItem(String key);

    Optional<T> getItemFromIndex(String key, String indexName);

    List<T> getItemsFromIndex(String key, String indexName);

    List<T> scanItems();

    List<T> queryByIndex(String indexName, QueryConditional queryConditional, Expression filterExpression);

    List<T> scan(Expression filterExpression);

    List<T> getItemsByKeys(List<String> keys);

    void updateItems(List<T> items);

    List<T> getItemsFromIndexWithSortKeyRange(
            String indexName,
            String partitionKey,
            long sortKeyCutoff,
            String sortKeyFieldName
    );

    Optional<T> getItem(String partitionKey, String sortKey);
}

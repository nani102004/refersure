package com.webapp.refermart.dao;

import java.util.List;
import java.util.Optional;

public abstract class AbstractDBDAO<T> {

    protected final DBStore<T> dbStore;

    protected AbstractDBDAO(final DBStore<T> dbStore) {
        this.dbStore = dbStore;
    }

    public void create(final T item) {
        dbStore.create(item);
    }

    public Optional<T> fetch(final String key) {
        return dbStore.getItem(key);
    }

    public void update(final T item) {
        dbStore.updateItem(item);
    }

    public void delete(final String key) {
        dbStore.deleteItem(key);
    }

    public Optional<T> getFromIndex(final String key, final String indexName) {
        return dbStore.getItemFromIndex(key, indexName);
    }

    public List<T> getAllFromIndex(final String key, final String indexName) {
        return dbStore.getItemsFromIndex(key, indexName);
    }

    public List<T> getAllItems() {
        return dbStore.scanItems();
    }


    public List<T> getItemsByKeys(final List<String> keys) {
        return dbStore.getItemsByKeys(keys);
    }

    public void updateItems(final List<T> items) {
        dbStore.updateItems(items);
    }

    public List<T> getItemsFromIndexWithSortKeyRange(
            String indexName,
            String partitionKey,
            long sortKeyCutoff,
            String sortKeyFieldName) {
        return dbStore.getItemsFromIndexWithSortKeyRange(
                indexName,
                partitionKey,
                sortKeyCutoff,
                sortKeyFieldName
        );
    }

    public Optional<T> fetch(final String partitionKey, final String sortKey) {
        return dbStore.getItem(partitionKey, sortKey);
    }

}

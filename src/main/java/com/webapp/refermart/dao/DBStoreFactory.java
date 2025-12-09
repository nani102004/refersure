package com.webapp.refermart.dao;

public interface DBStoreFactory {

    <T> DBStore<T> getStore(final Class<T> clazz);

    <T> DBStore<T> getStore(final Class<T> clazz, final String tableName);

}

package com.webapp.refermart.dao;

import com.webapp.refermart.exception.exceptionResolver.ExceptionResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.webapp.refermart.constant.BeanConstants.DYNAMO_DB_EXCEPTION_RESOLVER;

@Primary
@Component
public class DynamoDBStoreFactory implements DBStoreFactory {

    private final DynamoDbEnhancedClient enhancedClient;
    private final ExceptionResolver exceptionResolver;
    private final Map<Class<?>, DynamoDBStore<?>> daoCache = new ConcurrentHashMap<>();

    @Autowired
    public DynamoDBStoreFactory(final DynamoDbEnhancedClient enhancedClient,
                                @Qualifier(DYNAMO_DB_EXCEPTION_RESOLVER) final ExceptionResolver exceptionResolver) {
        this.enhancedClient = enhancedClient;
        this.exceptionResolver = exceptionResolver;
    }

    public <T> DynamoDBStore<T> getStore(final Class<T> clazz) {
        return getStore(clazz, clazz.getSimpleName());
    }

    @SuppressWarnings("unchecked")
    public <T> DynamoDBStore<T> getStore(final Class<T> clazz, final String tableName) {
        return (DynamoDBStore<T>) daoCache.computeIfAbsent(clazz,
                (clazzKey) -> new DynamoDBStore<>(enhancedClient, exceptionResolver, tableName, clazzKey));
    }
}
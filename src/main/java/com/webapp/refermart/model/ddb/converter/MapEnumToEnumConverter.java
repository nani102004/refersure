package com.webapp.refermart.model.ddb.converter;

import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Map;
import java.util.stream.Collectors;

public class MapEnumToEnumConverter<K extends Enum<K>, V extends Enum<V>> implements AttributeConverter<Map<K, V>> {
    private final Class<K> keyEnumType;
    private final Class<V> valueEnumType;

    public MapEnumToEnumConverter(Class<K> keyEnumType, Class<V> valueEnumType) {
        this.keyEnumType = keyEnumType;
        this.valueEnumType = valueEnumType;
    }

    @Override
    public AttributeValue transformFrom(Map<K, V> input) {
        if (input == null) {
            return AttributeValue.builder().m(Map.of()).build();
        }
        return AttributeValue.builder().m(
                input.entrySet().stream()
                        .collect(Collectors.toMap(
                                e -> e.getKey().name(),
                                e -> AttributeValue.builder().s(e.getValue().name()).build()
                        ))
        ).build();
    }

    @Override
    public Map<K, V> transformTo(AttributeValue input) {
        if (input == null || input.m() == null) {
            return Map.of();
        }
        return input.m().entrySet().stream()
                .collect(Collectors.toMap(
                        e -> Enum.valueOf(keyEnumType, e.getKey()),
                        e -> Enum.valueOf(valueEnumType, e.getValue().s())
                ));
    }

    @Override
    public EnhancedType<Map<K, V>> type() {
        return EnhancedType.mapOf(EnhancedType.of(keyEnumType), EnhancedType.of(valueEnumType));
    }

    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.M;
    }
}


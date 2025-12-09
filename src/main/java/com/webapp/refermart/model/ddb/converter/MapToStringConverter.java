package com.webapp.refermart.model.ddb.converter;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.webapp.refermart.exception.ServiceException;
import com.webapp.refermart.util.FileUtil;
import software.amazon.awssdk.enhanced.dynamodb.AttributeConverter;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Base64;
import java.util.Map;

public class MapToStringConverter implements AttributeConverter<Map<String, Object>> {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public AttributeValue transformFrom(Map<String, Object> input) {
        try {
            String json = objectMapper.writeValueAsString(input);
            byte[] compressed = FileUtil.compressFile(json.getBytes());
            String base64 = Base64.getEncoder().encodeToString(compressed);
            return AttributeValue.builder().s(base64).build();
        } catch (Exception e) {
            throw new ServiceException("Error serializing and compressing parsedResumeData", e);
        }
    }

    @Override
    public Map<String, Object> transformTo(AttributeValue input) {
        try {
            byte[] compressed = Base64.getDecoder().decode(input.s());
            String json = new String(FileUtil.decompressFile(compressed));
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (Exception e) {
            throw new ServiceException("Error decompressing and deserializing parsedResumeData", e);
        }
    }

    @Override
    public EnhancedType<Map<String, Object>> type() {
        return EnhancedType.mapOf(String.class, Object.class);
    }

    @Override
    public AttributeValueType attributeValueType() {
        return AttributeValueType.S;
    }
}


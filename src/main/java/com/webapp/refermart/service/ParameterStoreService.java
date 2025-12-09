package com.webapp.refermart.service;

import com.webapp.refermart.constant.ParameterStoreKeys;
import com.webapp.refermart.exception.exceptionResolver.ExceptionResolver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.ssm.SsmClient;
import software.amazon.awssdk.services.ssm.model.GetParameterRequest;
import software.amazon.awssdk.services.ssm.model.GetParameterResponse;

import static com.webapp.refermart.constant.BeanConstants.DEFAULT_EXCEPTION_RESOLVER;

@Slf4j
@Service
public class ParameterStoreService {

    private final SsmClient ssmClient;
    private final ExceptionResolver exceptionResolver;

    @Autowired
    public ParameterStoreService(final SsmClient ssmClient,
                                 @Qualifier(DEFAULT_EXCEPTION_RESOLVER) final ExceptionResolver exceptionResolver) {
        this.ssmClient = ssmClient;
        this.exceptionResolver = exceptionResolver;
    }

    public String getParameterValue(final ParameterStoreKeys parameterStoreKey) {
        return getParameterValue(parameterStoreKey.getKey());
    }

    public String getParameterValue(final String parameterKey) {
        final GetParameterRequest parameterRequest = GetParameterRequest.builder()
                .name(parameterKey)
                .build();

        String parameterValue;
        try {
            final GetParameterResponse parameterResponse = ssmClient.getParameter(parameterRequest);
            parameterValue = parameterResponse.parameter().value();
        } catch (final Exception ex) {
            throw exceptionResolver.resolveException(
                    "Unable to fetch value for parameter key: {} from parameter store", ex);
        }

        return parameterValue;
    }
}

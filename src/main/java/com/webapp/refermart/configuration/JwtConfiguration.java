package com.webapp.refermart.configuration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.services.ssm.SsmClient;
import software.amazon.awssdk.services.ssm.model.GetParameterRequest;
import software.amazon.awssdk.services.ssm.model.GetParameterResponse;

import static com.webapp.refermart.constant.ParameterStoreKeys.JWT_SECRET_KEY;

@Slf4j
@Configuration
public class JwtConfiguration {

    @Bean
    public String jwtSecretKey(final SsmClient ssmClient) {

        final GetParameterRequest parameterRequest = GetParameterRequest.builder()
                .name(JWT_SECRET_KEY.getKey())
                .build();

        String jwtSecretKey;
        try {
            final GetParameterResponse jwtSecretKeyParameter = ssmClient.getParameter(parameterRequest);
            jwtSecretKey = jwtSecretKeyParameter.parameter().value();
        } catch (final Exception ex) {
            log.error("Unable to fetch JWT secret key from parameter store", ex);
            throw ex;
        }
        return jwtSecretKey;
    }
}


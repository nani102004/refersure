package com.webapp.refermart.configuration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "app")
public class AppConfig {

    private long jwtTimeout;
    private String senderEmail;
    private String webURL;
    private String webDomain;
    private String s3BucketName;
    private long s3SignatureDurationInMinutes;
    private String resumeParsingQueueName;
    private String googleLlmApiKey;
    private Integer maxMarketPlaceQuota;
    private String resumeS3URL;
}


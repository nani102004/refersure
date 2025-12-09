package com.webapp.refermart.configuration;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.webapp.refermart.constant.ParameterStoreKeys;
import com.webapp.refermart.service.ParameterStoreService;
import lombok.Data;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Data
public class RazorpayConfig {
    @Bean
    public RazorpayClient razorpayClient(ParameterStoreService parameterStoreService) throws RazorpayException {
        return new RazorpayClient(parameterStoreService.getParameterValue(ParameterStoreKeys.RAZORPAY_KEY_ID), parameterStoreService.getParameterValue(ParameterStoreKeys.RAZORPAY_KEY_SECRET));
    }
}

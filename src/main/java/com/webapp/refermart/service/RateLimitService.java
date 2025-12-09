package com.webapp.refermart.service;

import com.webapp.refermart.constant.RateLimitConfig;
import com.webapp.refermart.dao.RateLimitRecordDAO;
import com.webapp.refermart.model.ddb.RateLimitRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RateLimitService {

    private final RateLimitRecordDAO rateLimitRecordDAO;

    public boolean isAllowed(RateLimitConfig config, Map<String, String> keyParams) {
        String key = config.buildKey(keyParams);
        long now = Instant.now().getEpochSecond();
        long expiresAt = now + config.getWindowInSeconds();

        Optional<RateLimitRecord> optionalRecord = rateLimitRecordDAO.fetch(key);

        if (optionalRecord.isEmpty() || optionalRecord.get().getExpiresIn() <= now) {
            rateLimitRecordDAO.create(
                RateLimitRecord.builder()
                    .rateLimitKey(key)
                    .expiresIn(expiresAt)
                    .requestCount(1)
                    .build()
            );
            return true;
        }

        RateLimitRecord record = optionalRecord.get();

        if (record.getRequestCount() < config.getLimit()) {
            record.setRequestCount(record.getRequestCount() + 1);
            rateLimitRecordDAO.update(record);
            return true;
        }

        return false;
    }
}

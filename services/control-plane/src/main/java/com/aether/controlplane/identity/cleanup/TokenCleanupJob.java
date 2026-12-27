package com.aether.controlplane.identity.cleanup;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;

@Slf4j
@Component
public class TokenCleanupJob {

    private static final String[] TABLE_NAMES = {
        "one_time_codes",
        "refresh_tokens"
    };

    private final JdbcTemplate jdbcTemplate;
    private final Duration retentionPeriod;
    private final int batchSize;

    public TokenCleanupJob(
        JdbcTemplate jdbcTemplate,
        @Value("${aether.cleanup.token-retention}") Duration retentionPeriod,
        @Value("${aether.cleanup.batch-size}") int batchSize) {
        this.jdbcTemplate = jdbcTemplate;
        this.retentionPeriod = retentionPeriod;
        this.batchSize = batchSize;
    }

    @Scheduled(cron = "${aether.cleanup.cron}")
    public void removeExpiredTokens() {
        Timestamp cutoffTime = Timestamp.from(Instant.now().minus(retentionPeriod));
        for (String tableName : TABLE_NAMES) {
            try {
                int deletedCount = deleteExpiredRows(tableName, cutoffTime);
                log.info("Token cleanup: deleted {} expired rows from {}", deletedCount, tableName);
            } catch (RuntimeException exception) {
                log.error("Token cleanup failed for {}", tableName, exception);
            }
        }
    }

    private int deleteExpiredRows(String tableName, Timestamp cutoffTime) {
        String deleteStatement = "DELETE FROM " + tableName + " WHERE id IN ("
            + "SELECT id FROM " + tableName + " WHERE expires_at < ? "
            + "LIMIT ? FOR UPDATE SKIP LOCKED)";
        int totalDeletedCount = 0;
        int batchDeletedCount;
        do {
            batchDeletedCount = jdbcTemplate.update(deleteStatement, cutoffTime, batchSize);
            totalDeletedCount += batchDeletedCount;
        } while (batchDeletedCount == batchSize);
        return totalDeletedCount;
    }
}

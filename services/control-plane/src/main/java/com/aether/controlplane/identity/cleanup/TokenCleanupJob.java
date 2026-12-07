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

    private static final String[] TABLES = {
        "email_verification_tokens",
        "password_reset_tokens",
        "refresh_tokens"
    };

    private final JdbcTemplate jdbc;
    private final Duration retention;
    private final int batchSize;

    public TokenCleanupJob(
        JdbcTemplate jdbc,
        @Value("${aether.cleanup.token-retention}") Duration retention,
        @Value("${aether.cleanup.batch-size}") int batchSize) {
        this.jdbc = jdbc;
        this.retention = retention;
        this.batchSize = batchSize;
    }

    @Scheduled(cron = "${aether.cleanup.cron}")
    public void run() {
        Timestamp cutoff = Timestamp.from(Instant.now().minus(retention));
        for (String table : TABLES) {
            try {
                int deleted = purge(table, cutoff);
                log.info("Token cleanup: deleted {} expired rows from {}", deleted, table);
            } catch (RuntimeException e) {
                log.error("Token cleanup failed for {}", table, e);
            }
        }
    }

    private int purge(String table, Timestamp cutoff) {
        String sql = "DELETE FROM " + table + " WHERE id IN ("
            + "SELECT id FROM " + table + " WHERE expires_at < ? "
            + "LIMIT ? FOR UPDATE SKIP LOCKED)";
        int total = 0;
        int n;
        do {
            n = jdbc.update(sql, cutoff, batchSize);
            total += n;
        } while (n == batchSize);
        return total;
    }
}

package com.rise.news.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class DbMigrationRunner implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        try {
            log.info("Checking if is_premium column needs to be added to news table...");
            jdbcTemplate.execute("ALTER TABLE news ADD COLUMN is_premium tinyint(1) DEFAULT 0;");
            log.info("Successfully added is_premium column to news table.");
        } catch (Exception e) {
            log.info("Column is_premium might already exist or table is missing. Error message (can be ignored if column exists): {}", e.getMessage());
        }
    }
}

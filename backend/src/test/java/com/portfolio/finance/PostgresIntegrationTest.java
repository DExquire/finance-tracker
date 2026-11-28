package com.portfolio.finance;

import com.portfolio.finance.repo.TransactionRepository;
import com.portfolio.finance.repo.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Boots the full app against a real PostgreSQL (via Testcontainers) using the "postgres" profile,
 * verifying that Flyway migrations apply and seed data lands. Requires a running Docker engine
 * (OrbStack / Docker Desktop locally; preinstalled on CI runners).
 */
@SpringBootTest
@ActiveProfiles("postgres")
@Testcontainers
class PostgresIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    TransactionRepository transactions;

    @Autowired
    UserRepository users;

    @Test
    void flywayMigratesAndSeeds() {
        assertTrue(transactions.count() >= 30, "Flyway seed (V2) should have inserted transactions");
        assertTrue(users.count() >= 2, "Flyway seed (V3) should have created default accounts");
    }
}

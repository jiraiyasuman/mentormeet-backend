package com.__on_1_mentor_meet_labmetrix_internships_backend.config;

import java.sql.Connection;
import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatabaseConfig {

    private static final Logger log =
            LoggerFactory.getLogger(DatabaseConfig.class);

    @Bean
    public CommandLineRunner verifyDatabaseConnection(
            DataSource dataSource) {

        return args -> {

            try (Connection connection =
                    dataSource.getConnection()) {

                if (connection.isValid(5)) {

                    log.info("Supabase database connected successfully");

                    log.info("Database: {}",
                            connection.getCatalog());

                    log.info("Database version: {}",
                            connection.getMetaData()
                                    .getDatabaseProductVersion());

                } else {
                    throw new IllegalStateException(
                            "Invalid database connection");
                }

            } catch (Exception e) {

                log.error("Supabase connection failed", e);

                throw new IllegalStateException(
                        "Database connection failed", e);
            }
        };
    }
}
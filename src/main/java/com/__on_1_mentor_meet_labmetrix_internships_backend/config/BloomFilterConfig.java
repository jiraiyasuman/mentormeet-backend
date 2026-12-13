package com.__on_1_mentor_meet_labmetrix_internships_backend.config;

import com.google.common.hash.BloomFilter;
import com.google.common.hash.Funnels;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;

@Configuration
public class BloomFilterConfig {

    @Bean("mentorUsernameBloomFilter")
    public BloomFilter<String> mentorUsernameBloomFilter() {

        return BloomFilter.create(
            Funnels.stringFunnel(StandardCharsets.UTF_8),
            1_000_000,
            0.01
        );
    }

    @Bean("studentUsernameBloomFilter")
    public BloomFilter<String> studentUsernameBloomFilter() {

        return BloomFilter.create(
            Funnels.stringFunnel(StandardCharsets.UTF_8),
            1_000_000,
            0.01
        );
    }
}
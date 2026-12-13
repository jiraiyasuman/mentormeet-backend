package com.__on_1_mentor_meet_labmetrix_internships_backend.config.security;

import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.StudentUserRepository;
import com.google.common.hash.BloomFilter;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class StudentUsernameBloomFilterService {

    private final BloomFilter<String> bloomFilter;

    private final StudentUserRepository studentRepository;

    public StudentUsernameBloomFilterService(

        @Qualifier("studentUsernameBloomFilter")
        BloomFilter<String> bloomFilter,

        StudentUserRepository studentRepository
    ) {
        this.bloomFilter = bloomFilter;
        this.studentRepository = studentRepository;
    }

    @PostConstruct
    public void initializeBloomFilter() {

        studentRepository.findAllUsernames()
                .stream()
                .map(this::normalize)
                .forEach(bloomFilter::put);
    }

    public boolean isUsernameAvailable(String username) {

        String normalizedUsername = normalize(username);

        // Negative result: skip database lookup
        if (!bloomFilter.mightContain(normalizedUsername)) {
            return true;
        }

        // Positive result: verify against PostgreSQL
        return !studentRepository
                .existsByUsername(normalizedUsername);
    }

    public void addUsername(String username) {

        bloomFilter.put(normalize(username));
    }

    public String normalize(String username) {

        return username.trim().toLowerCase(Locale.ROOT);
    }
}

package com.__on_1_mentor_meet_labmetrix_internships_backend.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class StudentSecurityConfig {

    @Bean("studentAuthenticationProvider")
    public DaoAuthenticationProvider studentAuthenticationProvider(
            @Qualifier("studentUserDetailsService")
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean("studentAuthenticationManager")
    public AuthenticationManager studentAuthenticationManager(
            @Qualifier("studentAuthenticationProvider")
            DaoAuthenticationProvider provider) {

        return new ProviderManager(provider);
    }
}
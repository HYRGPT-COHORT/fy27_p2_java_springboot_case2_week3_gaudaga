package com.gaudaga.its.userservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Handles PasswordConfig responsibilities.
 */
@Configuration
public class PasswordConfig {

    /**
     * Provides a PasswordEncoder bean used by user-service for hashing and verifying passwords.
     *
     * @return BCrypt-based password encoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

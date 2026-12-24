package com.devconnect.DevConnect.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${bcrypt.costFactor}")
    private int bCryptCostFactor;

    /**
     * Temporary security configuration for Lecture 09.
     * All endpoints are permitted while we build the auth layer.
     * This will be replaced with proper JWT security in Lecture 10.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF — we are building a stateless REST API (not a browser form app)
                .csrf(AbstractHttpConfigurer::disable)
                // Permit all requests for now
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                );

        return http.build();
    }

    /**
     * BCryptPasswordEncoder with cost factor 12.
     *
     * Cost 12 means 2^12 = 4,096 iterations.
     * Each hash takes approximately 400ms on typical server hardware.
     * This makes brute-force attacks extremely slow.
     *
     * This bean is application-scoped — create once, reuse everywhere.
     * Never instantiate BCryptPasswordEncoder inline in your service classes.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(bCryptCostFactor);
    }
}
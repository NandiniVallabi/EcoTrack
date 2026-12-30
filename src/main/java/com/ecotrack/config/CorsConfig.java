package com.ecotrack.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * CORS configuration for EcoTrackAI.
 *
 * Allowed origins are driven by the ALLOWED_ORIGINS environment variable,
 * which prevents hardcoding production URLs and supports multiple origins
 * (comma-separated). Falls back to localhost:4200 for local development.
 *
 * Note: setAllowedOriginPatterns() is used instead of setAllowedOrigins()
 * because it supports wildcard patterns without conflicting with
 * allowCredentials(true) in Spring Security 6+.
 */
@Configuration
public class CorsConfig {

    @Value("${allowed.origins:http://localhost:4200}")
    private String allowedOrigins;

    @Bean
    CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        // Parse comma-separated origins from environment variable
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        // Use allowedOriginPatterns to avoid conflicts with Spring Security 6+
        configuration.setAllowedOriginPatterns(origins);

        configuration.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "DELETE", "OPTIONS"
        ));

        configuration.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "Accept",
                "Origin",
                "X-Requested-With"
        ));

        configuration.setExposedHeaders(List.of("Content-Disposition"));

        configuration.setAllowCredentials(false);

        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
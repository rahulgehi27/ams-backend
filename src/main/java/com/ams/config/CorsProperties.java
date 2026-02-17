package com.ams.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Type-safe CORS configuration properties.
 *
 * @param allowedOrigins list of allowed origins (never use "*" in production)
 * @param allowedMethods HTTP methods to allow
 * @param allowedHeaders headers to allow
 * @param allowCredentials whether credentials (cookies, Authorization) are allowed
 */
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(
        List<String> allowedOrigins,
        List<String> allowedMethods,
        List<String> allowedHeaders,
        boolean allowCredentials
) {
    public CorsProperties {
        if (allowedOrigins == null || allowedOrigins.isEmpty()) {
            allowedOrigins = List.of("http://localhost:3000");
        }
        if (allowedMethods == null || allowedMethods.isEmpty()) {
            allowedMethods = List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");
        }
        if (allowedHeaders == null || allowedHeaders.isEmpty()) {
            allowedHeaders = List.of("Authorization", "Content-Type", "X-Requested-With");
        }
    }
}

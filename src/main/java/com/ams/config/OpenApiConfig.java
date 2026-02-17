package com.ams.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Springdoc OpenAPI configuration.
 * Authentication scheme will be added once the auth strategy is decided.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AMS Backend API")
                        .description("Asset Management System — backend REST API")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("AMS Team")));
    }
}

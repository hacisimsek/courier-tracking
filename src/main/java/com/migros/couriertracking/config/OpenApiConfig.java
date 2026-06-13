package com.migros.couriertracking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI metadata for the interactive API documentation
 * exposed at {@code /swagger-ui.html}.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI courierTrackingOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Courier Tracking API")
                .version("1.0.0")
                .description("""
                        Streaming courier geolocation tracking.
                        Detects Migros store entrances (100m radius, 1-minute re-entry
                        suppression) and computes total travel distance per courier.""")
                .license(new License().name("MIT")));
    }
}

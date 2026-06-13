package com.migros.couriertracking.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Enables typed configuration binding for the application.
 */
@Configuration
@EnableConfigurationProperties(GeofenceProperties.class)
public class AppConfig {
}

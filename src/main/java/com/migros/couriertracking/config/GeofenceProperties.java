package com.migros.couriertracking.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Externalized geofence business rules.
 *
 * @param radiusMeters          entrance radius around a store (case: 100m)
 * @param reentryWindowSeconds  suppression window for re-entries to the same
 *                              store (case: 60s)
 * @param storesResource        Spring resource location of the store catalog
 */
@ConfigurationProperties(prefix = "geofence")
public record GeofenceProperties(
        double radiusMeters,
        long reentryWindowSeconds,
        String storesResource
) {
}

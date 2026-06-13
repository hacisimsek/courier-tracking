package com.migros.couriertracking.dto;

import com.migros.couriertracking.domain.CourierLocation;
import com.migros.couriertracking.domain.GeoPoint;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

/**
 * Incoming courier geolocation ping.
 *
 * @param courierId courier identifier
 * @param time      ISO-8601 instant the position was recorded (e.g. 2024-01-01T10:00:00Z)
 * @param lat       latitude in decimal degrees
 * @param lng       longitude in decimal degrees
 */
public record LocationRequest(
        @NotBlank(message = "courierId is required")
        String courierId,

        @NotNull(message = "time is required")
        Instant time,

        @NotNull(message = "lat is required")
        @DecimalMin(value = "-90.0", message = "lat must be >= -90")
        @DecimalMax(value = "90.0", message = "lat must be <= 90")
        Double lat,

        @NotNull(message = "lng is required")
        @DecimalMin(value = "-180.0", message = "lng must be >= -180")
        @DecimalMax(value = "180.0", message = "lng must be <= 180")
        Double lng
) {

    public CourierLocation toDomain() {
        return new CourierLocation(courierId, time, new GeoPoint(lat, lng));
    }
}

package com.migros.couriertracking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Entry point for the Courier Tracking application.
 *
 * <p>Ingests streaming courier geolocations, detects Migros store entrances
 * (100m geofence with a 1-minute re-entry suppression window) and tracks the
 * total distance each courier travels.</p>
 */
@EnableAsync
@SpringBootApplication
public class CourierTrackingApplication {

    public static void main(String[] args) {
        SpringApplication.run(CourierTrackingApplication.class, args);
    }
}

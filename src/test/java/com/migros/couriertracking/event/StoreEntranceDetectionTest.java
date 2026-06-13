package com.migros.couriertracking.event;

import com.migros.couriertracking.config.GeofenceProperties;
import com.migros.couriertracking.domain.CourierLocation;
import com.migros.couriertracking.domain.GeoPoint;
import com.migros.couriertracking.domain.Store;
import com.migros.couriertracking.geo.HaversineDistanceCalculator;
import com.migros.couriertracking.repository.inmemory.InMemoryStoreEntranceRepository;
import com.migros.couriertracking.repository.inmemory.InMemoryStoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Covers the two business rules: the 100m entrance radius and the 1-minute
 * re-entry suppression window.
 */
class StoreEntranceDetectionTest {

    private static final String COURIER = "courier-1";
    private static final GeoPoint ATASEHIR = new GeoPoint(40.9923307, 29.1244229);
    private static final double METERS_PER_LAT_DEGREE = 111_320.0;
    private static final Instant T0 = Instant.parse("2024-01-01T10:00:00Z");

    private InMemoryStoreEntranceRepository entranceRepository;
    private StoreEntranceListener listener;

    @BeforeEach
    void setUp() {
        InMemoryStoreRepository storeRepository = new InMemoryStoreRepository();
        storeRepository.replaceAll(List.of(new Store("atasehir", "Ataşehir MMM Migros", ATASEHIR)));
        entranceRepository = new InMemoryStoreEntranceRepository();
        GeofenceProperties props = new GeofenceProperties(100, 60, "classpath:stores.json");
        listener = new StoreEntranceListener(
                storeRepository, entranceRepository, new HaversineDistanceCalculator(), props);
    }

    private void ping(GeoPoint point, Instant time) {
        listener.onLocationReceived(new LocationReceivedEvent(new CourierLocation(COURIER, time, point)));
    }

    /** A point shifted {@code meters} north of the store. */
    private static GeoPoint metersNorth(double meters) {
        return new GeoPoint(ATASEHIR.lat() + meters / METERS_PER_LAT_DEGREE, ATASEHIR.lng());
    }

    @Test
    void entranceWithinRadiusIsLogged() {
        ping(metersNorth(50), T0);
        assertThat(entranceRepository.findByCourierId(COURIER)).hasSize(1);
    }

    @Test
    void pingOutsideRadiusIsNotLogged() {
        ping(metersNorth(150), T0);
        assertThat(entranceRepository.findByCourierId(COURIER)).isEmpty();
    }

    @Test
    void reentryWithinOneMinuteIsNotCounted() {
        ping(metersNorth(50), T0);
        ping(metersNorth(50), T0.plus(Duration.ofSeconds(30)));
        assertThat(entranceRepository.findByCourierId(COURIER)).hasSize(1);
    }

    @Test
    void reentryAfterOneMinuteIsCounted() {
        ping(metersNorth(50), T0);
        ping(metersNorth(50), T0.plus(Duration.ofSeconds(120)));
        assertThat(entranceRepository.findByCourierId(COURIER)).hasSize(2);
    }
}

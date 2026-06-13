package com.migros.couriertracking.service;

import com.migros.couriertracking.domain.CourierLocation;
import com.migros.couriertracking.domain.GeoPoint;
import com.migros.couriertracking.event.LocationReceivedEvent;
import com.migros.couriertracking.event.TravelDistanceListener;
import com.migros.couriertracking.geo.HaversineDistanceCalculator;
import com.migros.couriertracking.repository.inmemory.InMemoryCourierStateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class TravelDistanceServiceTest {

    private static final String COURIER = "courier-1";

    private TravelDistanceListener listener;
    private TravelDistanceService service;

    @BeforeEach
    void setUp() {
        InMemoryCourierStateRepository repository = new InMemoryCourierStateRepository();
        listener = new TravelDistanceListener(repository, new HaversineDistanceCalculator());
        service = new TravelDistanceService(repository);
    }

    private void ping(double lat, double lng) {
        listener.onLocationReceived(new LocationReceivedEvent(
                new CourierLocation(COURIER, Instant.now(), new GeoPoint(lat, lng))));
    }

    @Test
    void unknownCourierHasZeroDistance() {
        assertThat(service.getTotalTravelDistance("nobody")).isEqualTo(0.0);
    }

    @Test
    void singlePingHasZeroDistance() {
        ping(0, 0);
        assertThat(service.getTotalTravelDistance(COURIER)).isEqualTo(0.0);
    }

    @Test
    void accumulatesConsecutiveSegments() {
        // Three points along the equator, one degree apart each (~111.2 km per hop).
        ping(0, 0);
        ping(0, 1);
        ping(0, 2);
        assertThat(service.getTotalTravelDistance(COURIER))
                .isCloseTo(222_390, org.assertj.core.data.Offset.offset(200.0));
    }
}

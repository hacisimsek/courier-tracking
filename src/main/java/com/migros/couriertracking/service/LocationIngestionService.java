package com.migros.couriertracking.service;

import com.migros.couriertracking.domain.CourierLocation;
import com.migros.couriertracking.event.LocationReceivedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Entry point for streamed courier locations. Validation has already happened
 * at the DTO boundary; this service simply publishes a {@link LocationReceivedEvent}
 * for each ping so the registered observers can process it.
 */
@Service
@RequiredArgsConstructor
public class LocationIngestionService {

    private final ApplicationEventPublisher eventPublisher;

    /** Ingests a single courier location. */
    public void ingest(CourierLocation location) {
        eventPublisher.publishEvent(new LocationReceivedEvent(location));
    }

    /** Ingests a batch of locations (high-throughput path). */
    public void ingestBatch(List<CourierLocation> locations) {
        locations.forEach(this::ingest);
    }
}

package com.migros.couriertracking.event;

import com.migros.couriertracking.domain.CourierLocation;

/**
 * Published whenever a courier location ping is ingested.
 *
 * <p>Design pattern: <b>Observer</b>. Ingestion publishes this event and stays
 * unaware of who consumes it; entrance detection and distance accumulation
 * subscribe independently, so new processors can be added without touching the
 * ingestion path.</p>
 */
public record LocationReceivedEvent(CourierLocation location) {
}

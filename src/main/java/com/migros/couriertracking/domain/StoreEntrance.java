package com.migros.couriertracking.domain;

import java.time.Instant;

/**
 * A logged event recording that a courier entered a store's geofence.
 *
 * @param courierId    courier that entered
 * @param storeId      store that was entered
 * @param storeName    store name (denormalized for convenient querying)
 * @param entranceTime timestamp of the entrance ping
 * @param point        courier coordinates at entrance
 */
public record StoreEntrance(
        String courierId,
        String storeId,
        String storeName,
        Instant entranceTime,
        GeoPoint point
) {
}

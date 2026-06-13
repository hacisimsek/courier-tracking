package com.migros.couriertracking.dto;

import com.migros.couriertracking.domain.StoreEntrance;

import java.time.Instant;

/**
 * Response describing a single logged store entrance.
 */
public record StoreEntranceResponse(
        String storeId,
        String storeName,
        Instant entranceTime,
        double lat,
        double lng
) {

    public static StoreEntranceResponse from(StoreEntrance entrance) {
        return new StoreEntranceResponse(
                entrance.storeId(),
                entrance.storeName(),
                entrance.entranceTime(),
                entrance.point().lat(),
                entrance.point().lng()
        );
    }
}

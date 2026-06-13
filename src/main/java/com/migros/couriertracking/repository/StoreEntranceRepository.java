package com.migros.couriertracking.repository;

import com.migros.couriertracking.domain.GeoPoint;
import com.migros.couriertracking.domain.Store;
import com.migros.couriertracking.domain.StoreEntrance;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Records store-entrance events and enforces the re-entry suppression rule.
 *
 * <p>Design pattern: <b>Repository</b>. Registration and the per-(courier,store)
 * de-duplication are performed atomically inside the implementation.</p>
 */
public interface StoreEntranceRepository {

    /**
     * Registers an entrance unless the same courier was already seen inside the
     * same store's radius within {@code reentryWindowSeconds}.
     *
     * @return the created entrance, or empty if suppressed as a re-entry.
     */
    Optional<StoreEntrance> registerEntrance(String courierId,
                                             Store store,
                                             Instant time,
                                             GeoPoint point,
                                             long reentryWindowSeconds);

    /** @return all entrances logged for the courier, in insertion order. */
    List<StoreEntrance> findByCourierId(String courierId);
}

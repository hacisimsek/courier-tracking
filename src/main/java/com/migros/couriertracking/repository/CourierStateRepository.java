package com.migros.couriertracking.repository;

import com.migros.couriertracking.domain.CourierState;

import java.util.Optional;
import java.util.function.UnaryOperator;

/**
 * Stores accumulated travel state per courier.
 *
 * <p>Design pattern: <b>Repository</b>. The single mutating method exposes an
 * atomic compute-and-swap so distance accumulation stays correct under
 * concurrent pings for the same courier, while the implementation detail
 * (here: {@code ConcurrentHashMap.compute}, lock-striped per courier) stays
 * hidden.</p>
 */
public interface CourierStateRepository {

    /**
     * Atomically updates the state for {@code courierId}.
     *
     * @param courierId the courier key
     * @param updater   receives the current state ({@code null} if none yet) and
     *                  returns the new state; executed atomically for this key
     * @return the resulting state
     */
    CourierState update(String courierId, UnaryOperator<CourierState> updater);

    /** @return current state for the courier, if any pings were recorded. */
    Optional<CourierState> findByCourierId(String courierId);
}

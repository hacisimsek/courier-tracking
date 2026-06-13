package com.migros.couriertracking.repository.inmemory;

import com.migros.couriertracking.domain.CourierState;
import com.migros.couriertracking.repository.CourierStateRepository;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;

/**
 * In-memory courier travel state backed by a {@link ConcurrentHashMap}.
 *
 * <p>Updates go through {@link ConcurrentHashMap#compute}, which holds a lock on
 * only the affected bin (lock striping). Two pings for different couriers never
 * contend; two pings for the same courier are serialized, keeping the running
 * distance consistent without a global lock.</p>
 */
@Repository
public class InMemoryCourierStateRepository implements CourierStateRepository {

    private final Map<String, CourierState> states = new ConcurrentHashMap<>();

    @Override
    public CourierState update(String courierId, UnaryOperator<CourierState> updater) {
        return states.compute(courierId, (key, current) -> updater.apply(current));
    }

    @Override
    public Optional<CourierState> findByCourierId(String courierId) {
        return Optional.ofNullable(states.get(courierId));
    }
}

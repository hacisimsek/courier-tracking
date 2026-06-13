package com.migros.couriertracking.event;

import com.migros.couriertracking.domain.CourierLocation;
import com.migros.couriertracking.domain.CourierState;
import com.migros.couriertracking.geo.DistanceCalculator;
import com.migros.couriertracking.repository.CourierStateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Observer that accumulates each courier's total travel distance.
 *
 * <p>On every ping it atomically extends the courier's state by the distance
 * from the previous point to the new one. The atomic compute-and-swap in the
 * repository guarantees the running total stays consistent even when pings for
 * the same courier are processed concurrently.</p>
 */
@Component
@RequiredArgsConstructor
public class TravelDistanceListener {

    private final CourierStateRepository courierStateRepository;
    private final DistanceCalculator distanceCalculator;

    @EventListener
    public void onLocationReceived(LocationReceivedEvent event) {
        CourierLocation location = event.location();

        courierStateRepository.update(location.courierId(), current -> {
            if (current == null) {
                return CourierState.first(location.point());
            }
            double segment = distanceCalculator.distanceMeters(current.lastPoint(), location.point());
            return current.advancedTo(location.point(), segment);
        });
    }
}

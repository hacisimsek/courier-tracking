package com.migros.couriertracking.service;

import com.migros.couriertracking.repository.CourierStateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Answers total-travel-distance queries.
 */
@Service
@RequiredArgsConstructor
public class TravelDistanceService {

    private final CourierStateRepository courierStateRepository;

    /**
     * Total distance travelled by the courier, in meters.
     *
     * <p>This is the method signature requested by the case
     * ({@code Double getTotalTravelDistance(courierId)}). Returns {@code 0.0}
     * for an unknown courier or one with a single recorded point.</p>
     */
    public Double getTotalTravelDistance(String courierId) {
        return courierStateRepository.findByCourierId(courierId)
                .map(state -> state.totalDistanceMeters())
                .orElse(0.0);
    }
}

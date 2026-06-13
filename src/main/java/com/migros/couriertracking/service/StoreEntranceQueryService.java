package com.migros.couriertracking.service;

import com.migros.couriertracking.domain.StoreEntrance;
import com.migros.couriertracking.repository.StoreEntranceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Answers queries about logged store entrances.
 */
@Service
@RequiredArgsConstructor
public class StoreEntranceQueryService {

    private final StoreEntranceRepository entranceRepository;

    /** @return entrances logged for the courier, in chronological insertion order. */
    public List<StoreEntrance> getEntrances(String courierId) {
        return entranceRepository.findByCourierId(courierId);
    }
}

package com.migros.couriertracking.controller;

import com.migros.couriertracking.dto.StoreEntranceResponse;
import com.migros.couriertracking.dto.TotalDistanceResponse;
import com.migros.couriertracking.service.StoreEntranceQueryService;
import com.migros.couriertracking.service.TravelDistanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Query endpoints for courier travel distance and store entrances.
 */
@RestController
@RequestMapping("/api/v1/couriers")
@RequiredArgsConstructor
@Tag(name = "Couriers", description = "Query courier travel distance and entrances")
public class CourierController {

    private final TravelDistanceService travelDistanceService;
    private final StoreEntranceQueryService entranceQueryService;

    @Operation(summary = "Total distance travelled by a courier (meters)")
    @GetMapping("/{courierId}/total-distance")
    public TotalDistanceResponse getTotalDistance(@PathVariable String courierId) {
        Double distance = travelDistanceService.getTotalTravelDistance(courierId);
        return new TotalDistanceResponse(courierId, distance);
    }

    @Operation(summary = "Store entrances logged for a courier")
    @GetMapping("/{courierId}/entrances")
    public List<StoreEntranceResponse> getEntrances(@PathVariable String courierId) {
        return entranceQueryService.getEntrances(courierId).stream()
                .map(StoreEntranceResponse::from)
                .toList();
    }
}

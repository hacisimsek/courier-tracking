package com.migros.couriertracking.controller;

import com.migros.couriertracking.dto.StoreResponse;
import com.migros.couriertracking.repository.StoreRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Read-only access to the loaded store catalog.
 */
@RestController
@RequestMapping("/api/v1/stores")
@RequiredArgsConstructor
@Tag(name = "Stores", description = "Loaded Migros store catalog")
public class StoreController {

    private final StoreRepository storeRepository;

    @Operation(summary = "List all loaded stores")
    @GetMapping
    public List<StoreResponse> getStores() {
        return storeRepository.findAll().stream()
                .map(StoreResponse::from)
                .toList();
    }
}

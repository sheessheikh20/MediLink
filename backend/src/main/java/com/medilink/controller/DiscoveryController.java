package com.medilink.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.dto.DiscoveryResponse;
import com.medilink.service.DiscoveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/discovery")
public class DiscoveryController {

    @Autowired
    private DiscoveryService discoveryService;

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<DiscoveryResponse>>> searchNearby(
            @RequestParam Double lat,
            @RequestParam Double lng,
            @RequestParam(defaultValue = "5.0") Double radius,
            @RequestParam String query,
            @RequestParam(defaultValue = "distance") String sortBy) {

        List<DiscoveryResponse> results = discoveryService.searchNearbyMedicines(lat, lng, radius, query, sortBy);
        ApiResponse<List<DiscoveryResponse>> response = new ApiResponse<>(
                200,
                "Smart medicine discovery search complete. Found " + results.size() + " matches.",
                results
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/alternatives/{medicineId}")
    public ResponseEntity<ApiResponse<List<DiscoveryResponse>>> getAlternatives(
            @PathVariable Long medicineId,
            @RequestParam Double lat,
            @RequestParam Double lng,
            @RequestParam(defaultValue = "5.0") Double radius) {

        List<DiscoveryResponse> results = discoveryService.findGenericAlternatives(medicineId, lat, lng, radius);
        ApiResponse<List<DiscoveryResponse>> response = new ApiResponse<>(
                200,
                "Generic and low-cost alternative medicines list complete. Found " + results.size() + " matches.",
                results
        );
        return ResponseEntity.ok(response);
    }
}

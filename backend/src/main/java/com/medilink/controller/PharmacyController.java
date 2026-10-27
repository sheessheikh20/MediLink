package com.medilink.controller;

import com.medilink.dto.*;
import com.medilink.model.Employee;
import com.medilink.model.Pharmacy;
import com.medilink.model.User;
import com.medilink.service.PharmacyService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/pharmacies")
public class PharmacyController {

    @Autowired
    private PharmacyService pharmacyService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PharmacyResponse>> registerPharmacy(
            @Valid @RequestBody PharmacyRequest request) {
        User user = getCurrentUser();
        Pharmacy pharmacy = pharmacyService.registerPharmacy(request, user);
        ApiResponse<PharmacyResponse> response = new ApiResponse<>(
                HttpStatus.CREATED.value(),
                "Pharmacy registered successfully. Pending administrator verification.",
                new PharmacyResponse(pharmacy)
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PharmacyResponse>> updatePharmacy(
            @PathVariable Long id,
            @Valid @RequestBody PharmacyRequest request) {
        User user = getCurrentUser();
        Pharmacy pharmacy = pharmacyService.updatePharmacy(id, request, user);
        ApiResponse<PharmacyResponse> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Pharmacy details updated successfully",
                new PharmacyResponse(pharmacy)
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/verify")
    public ResponseEntity<ApiResponse<PharmacyResponse>> verifyPharmacy(
            @PathVariable Long id) {
        User user = getCurrentUser();
        Pharmacy pharmacy = pharmacyService.verifyPharmacy(id, user);
        ApiResponse<PharmacyResponse> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Pharmacy approved and verified successfully",
                new PharmacyResponse(pharmacy)
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PharmacyResponse>> getPharmacyById(
            @PathVariable Long id) {
        Pharmacy pharmacy = pharmacyService.getPharmacyById(id);
        ApiResponse<PharmacyResponse> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Pharmacy fetched successfully",
                new PharmacyResponse(pharmacy)
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<?>> searchPharmacies(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false) Double radius,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        if (lat != null && lng != null) {
            // Geographic nearby search
            double searchRadius = radius != null ? radius : 5.0; // default 5km
            List<Pharmacy> list = pharmacyService.getNearbyPharmacies(lat, lng, searchRadius);
            List<PharmacyResponse> responseList = list.stream()
                    .map(PharmacyResponse::new)
                    .collect(Collectors.toList());
            ApiResponse<List<PharmacyResponse>> response = new ApiResponse<>(
                    HttpStatus.OK.value(),
                    "Nearby pharmacies fetched successfully",
                    responseList
            );
            return ResponseEntity.ok(response);
        } else {
            // General name search
            String searchQuery = name != null ? name : "";
            Page<Pharmacy> pageResult = pharmacyService.searchPharmaciesByName(searchQuery, page, size);
            Page<PharmacyResponse> mapped = pageResult.map(PharmacyResponse::new);
            ApiResponse<PageResponse<PharmacyResponse>> response = new ApiResponse<>(
                    HttpStatus.OK.value(),
                    "Pharmacies search completed",
                    new PageResponse<>(mapped)
            );
            return ResponseEntity.ok(response);
        }
    }

    @GetMapping("/owner")
    public ResponseEntity<ApiResponse<List<PharmacyResponse>>> getOwnerPharmacies() {
        User user = getCurrentUser();
        List<Pharmacy> list = pharmacyService.getOwnerPharmacies(user.getId());
        List<PharmacyResponse> responseList = list.stream()
                .map(PharmacyResponse::new)
                .collect(Collectors.toList());
        ApiResponse<List<PharmacyResponse>> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Owner pharmacies fetched successfully",
                responseList
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/unverified")
    public ResponseEntity<ApiResponse<List<PharmacyResponse>>> getUnverifiedPharmacies() {
        List<Pharmacy> list = pharmacyService.getUnverifiedPharmacies();
        List<PharmacyResponse> responseList = list.stream()
                .map(PharmacyResponse::new)
                .collect(Collectors.toList());
        ApiResponse<List<PharmacyResponse>> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Unverified pharmacies list fetched successfully",
                responseList
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/hours")
    public ResponseEntity<ApiResponse<String>> setOperatingHours(
            @PathVariable Long id,
            @RequestBody List<OperatingHoursRequest> hoursRequests) {
        User user = getCurrentUser();
        pharmacyService.setOperatingHours(id, hoursRequests, user);
        ApiResponse<String> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Operating hours configured successfully",
                "SUCCESS"
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/holidays")
    public ResponseEntity<ApiResponse<String>> addHoliday(
            @PathVariable Long id,
            @Valid @RequestBody HolidayRequest req) {
        User user = getCurrentUser();
        pharmacyService.addHoliday(id, req, user);
        ApiResponse<String> response = new ApiResponse<>(
                HttpStatus.CREATED.value(),
                "Holiday date added successfully",
                "SUCCESS"
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/{id}/employees")
    public ResponseEntity<ApiResponse<String>> hireEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest req) {
        User user = getCurrentUser();
        Employee emp = pharmacyService.addEmployee(id, req, user);
        ApiResponse<String> response = new ApiResponse<>(
                HttpStatus.CREATED.value(),
                "Pharmacy employee hired successfully as " + emp.getRole(),
                "SUCCESS"
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}

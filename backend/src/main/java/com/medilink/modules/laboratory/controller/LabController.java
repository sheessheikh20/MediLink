package com.medilink.modules.laboratory.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.model.User;
import com.medilink.modules.laboratory.dto.*;
import com.medilink.modules.laboratory.model.Lab;
import com.medilink.modules.laboratory.service.LabService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/labs")
public class LabController {

    @Autowired
    private LabService labService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    /** GET /api/v1/labs/my-lab */
    @GetMapping("/my-lab")
    public ResponseEntity<ApiResponse<LabResponse>> getMyLab() {
        User owner = getCurrentUser();
        Lab lab = labService.getMyLab(owner);
        return ResponseEntity.ok(new ApiResponse<>(200, "My lab profile loaded", new LabResponse(lab)));
    }

    /** GET /api/v1/labs/nearby */
    @GetMapping("/nearby")
    public ResponseEntity<ApiResponse<List<LabResponse>>> getNearbyLabs(
            @RequestParam Double lat,
            @RequestParam Double lng,
            @RequestParam Double radius) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Labs retrieved successfully",
                labService.findNearbyLabs(lat, lng, radius)));
    }

    /** GET /api/v1/labs/{id}/tests */
    @GetMapping("/{id}/tests")
    public ResponseEntity<ApiResponse<List<LabTestResponse>>> getLabTests(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Lab tests retrieved successfully",
                labService.getLabTests(id)));
    }

    /** POST /api/v1/labs/bookings */
    @PostMapping("/bookings")
    public ResponseEntity<ApiResponse<LabBookingResponse>> bookTest(
            @Valid @RequestBody LabBookingRequest req) {
        User patient = getCurrentUser();
        return ResponseEntity.ok(new ApiResponse<>(200, "Lab test booked successfully",
                labService.bookTest(req, patient)));
    }

    /** GET /api/v1/labs/bookings/patient */
    @GetMapping("/bookings/patient")
    public ResponseEntity<ApiResponse<List<LabBookingResponse>>> getPatientBookings() {
        User patient = getCurrentUser();
        return ResponseEntity.ok(new ApiResponse<>(200, "Patient bookings loaded",
                labService.getPatientBookings(patient)));
    }

    /** GET /api/v1/labs/bookings/lab/{labId} */
    @GetMapping("/bookings/lab/{labId}")
    public ResponseEntity<ApiResponse<List<LabBookingResponse>>> getLabBookings(@PathVariable Long labId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Lab bookings loaded",
                labService.getLabBookings(labId)));
    }

    /** PUT /api/v1/labs/bookings/{id}/collect */
    @PutMapping("/bookings/{id}/collect")
    public ResponseEntity<ApiResponse<LabBookingResponse>> collectSample(@PathVariable Long id) {
        User staff = getCurrentUser();
        return ResponseEntity.ok(new ApiResponse<>(200, "Sample status marked as collected",
                labService.collectSample(id, staff)));
    }

    /** PUT /api/v1/labs/bookings/{id}/report */
    @PutMapping("/bookings/{id}/report")
    public ResponseEntity<ApiResponse<LabBookingResponse>> uploadReport(
            @PathVariable Long id,
            @Valid @RequestBody LabReportUploadRequest req) {
        User staff = getCurrentUser();
        return ResponseEntity.ok(new ApiResponse<>(200, "Report uploaded and booking completed",
                labService.uploadReport(id, req, staff)));
    }
}

package com.medilink.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.dto.ReservationRequest;
import com.medilink.dto.ReservationResponse;
import com.medilink.model.User;
import com.medilink.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReservationResponse>> createReservation(
            @Valid @RequestBody ReservationRequest request) {
        User user = getCurrentUser();
        ReservationResponse res = reservationService.createReservation(request, user);
        ApiResponse<ReservationResponse> response = new ApiResponse<>(
                HttpStatus.CREATED.value(),
                "Medicine reservation registered successfully. QR token generated.",
                res
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/{id}/verify")
    public ResponseEntity<ApiResponse<ReservationResponse>> verifyPickup(
            @PathVariable Long id) {
        User user = getCurrentUser();
        ReservationResponse res = reservationService.verifyPickup(id, user);
        ApiResponse<ReservationResponse> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Reservation collection verified successfully.",
                res
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<ReservationResponse>> cancelReservation(
            @PathVariable Long id) {
        User user = getCurrentUser();
        ReservationResponse res = reservationService.cancelReservation(id, user);
        ApiResponse<ReservationResponse> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Reservation cancelled successfully.",
                res
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/patient")
    public ResponseEntity<ApiResponse<List<ReservationResponse>>> getPatientReservations() {
        User user = getCurrentUser();
        List<ReservationResponse> list = reservationService.getPatientReservations(user.getId());
        ApiResponse<List<ReservationResponse>> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Patient reservations list retrieved successfully",
                list
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/pharmacy/{pharmacyId}")
    public ResponseEntity<ApiResponse<List<ReservationResponse>>> getPharmacyReservations(
            @PathVariable Long pharmacyId) {
        List<ReservationResponse> list = reservationService.getPharmacyReservations(pharmacyId);
        ApiResponse<List<ReservationResponse>> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Pharmacy incoming bookings fetched successfully",
                list
        );
        return ResponseEntity.ok(response);
    }
}

package com.medilink.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.dto.PrescriptionResponse;
import com.medilink.model.User;
import com.medilink.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/prescriptions")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PrescriptionResponse>> uploadPrescription(
            @RequestParam("file") MultipartFile file) {
        User user = getCurrentUser();
        PrescriptionResponse res = prescriptionService.uploadPrescription(file, user);
        ApiResponse<PrescriptionResponse> response = new ApiResponse<>(
                HttpStatus.CREATED.value(),
                "Prescription document uploaded and parsed. Awaiting pharmacist approval.",
                res
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> getHistory() {
        User user = getCurrentUser();
        List<PrescriptionResponse> history = prescriptionService.getPatientHistory(user.getId());
        ApiResponse<List<PrescriptionResponse>> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Patient prescription upload history fetched successfully",
                history
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> getPending() {
        List<PrescriptionResponse> pending = prescriptionService.getPendingReview();
        ApiResponse<List<PrescriptionResponse>> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Pending prescription review log fetched successfully",
                pending
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> approvePrescription(
            @PathVariable Long id) {
        User user = getCurrentUser();
        PrescriptionResponse res = prescriptionService.approvePrescription(id, user);
        ApiResponse<PrescriptionResponse> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Prescription validation approved successfully",
                res
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> rejectPrescription(
            @PathVariable Long id) {
        User user = getCurrentUser();
        PrescriptionResponse res = prescriptionService.rejectPrescription(id, user);
        ApiResponse<PrescriptionResponse> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Prescription validation rejected successfully",
                res
        );
        return ResponseEntity.ok(response);
    }
}

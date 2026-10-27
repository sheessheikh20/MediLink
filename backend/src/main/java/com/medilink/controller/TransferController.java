package com.medilink.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.dto.TransferRequestDto;
import com.medilink.dto.TransferRequestResponse;
import com.medilink.model.User;
import com.medilink.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transfers")
public class TransferController {

    @Autowired
    private TransferService transferService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    /** Patient: find nearby fulfillment options before creating a request */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<TransferRequestResponse.TransferItemDto>>> search(
            @RequestParam Long requestingPharmacyId,
            @RequestParam Long medicineId,
            @RequestParam Integer quantity) {
        List<TransferRequestResponse.TransferItemDto> result =
                transferService.searchFulfillmentOptions(requestingPharmacyId, medicineId, quantity);
        return ResponseEntity.ok(new ApiResponse<>(200, "Nearby pharmacies with stock found", result));
    }

    /** Patient: create transfer request (auto-selects best nearby fulfillment pharmacy) */
    @PostMapping("/request")
    public ResponseEntity<ApiResponse<TransferRequestResponse>> createRequest(
            @Valid @RequestBody TransferRequestDto dto) {
        User patient = getCurrentUser();
        TransferRequestResponse result = transferService.createTransferRequest(dto, patient);
        return ResponseEntity.ok(new ApiResponse<>(200, "Transfer request created. Pickup OTP: " + result.getPickupOtp(), result));
    }

    /** Owner: list incoming transfer requests (pharmacy is fulfillment source) */
    @GetMapping("/incoming/{pharmacyId}")
    public ResponseEntity<ApiResponse<List<TransferRequestResponse>>> incoming(@PathVariable Long pharmacyId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Incoming transfers loaded",
                transferService.getIncomingTransfers(pharmacyId)));
    }

    /** Owner: list outgoing transfer requests (pharmacy initiated the request) */
    @GetMapping("/outgoing/{pharmacyId}")
    public ResponseEntity<ApiResponse<List<TransferRequestResponse>>> outgoing(@PathVariable Long pharmacyId) {
        return ResponseEntity.ok(new ApiResponse<>(200, "Outgoing transfers loaded",
                transferService.getOutgoingTransfers(pharmacyId)));
    }

    /** Patient: list their transfer history */
    @GetMapping("/patient")
    public ResponseEntity<ApiResponse<List<TransferRequestResponse>>> patientHistory() {
        User user = getCurrentUser();
        return ResponseEntity.ok(new ApiResponse<>(200, "Patient transfer history loaded",
                transferService.getPatientTransfers(user.getId())));
    }

    /** Owner (fulfillment): accept, reject or fulfill transfer */
    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<TransferRequestResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        User user = getCurrentUser();
        TransferRequestResponse result = transferService.updateTransferStatus(id, status, user);
        return ResponseEntity.ok(new ApiResponse<>(200, "Transfer status updated to: " + status, result));
    }
}

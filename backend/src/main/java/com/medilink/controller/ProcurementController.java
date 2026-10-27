package com.medilink.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.dto.PurchaseOrderRequest;
import com.medilink.dto.PurchaseOrderResponse;
import com.medilink.model.Supplier;
import com.medilink.model.User;
import com.medilink.service.ProcurementService;
import com.medilink.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/procurement")
public class ProcurementController {

    @Autowired
    private ProcurementService procurementService;

    @Autowired
    private SupplierService supplierService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @PostMapping("/orders")
    public ResponseEntity<ApiResponse<PurchaseOrderResponse>> createPO(
            @Valid @RequestBody PurchaseOrderRequest req) {
        PurchaseOrderResponse result = procurementService.createPurchaseOrder(req);
        ApiResponse<PurchaseOrderResponse> response = new ApiResponse<>(200, "Purchase Order placed successfully", result);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/orders/pharmacy/{pharmacyId}")
    public ResponseEntity<ApiResponse<List<PurchaseOrderResponse>>> getPharmacyPOs(
            @PathVariable Long pharmacyId) {
        List<PurchaseOrderResponse> result = procurementService.getPharmacyPOList(pharmacyId);
        ApiResponse<List<PurchaseOrderResponse>> response = new ApiResponse<>(200, "Pharmacy Purchase Orders loaded", result);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/orders/supplier")
    public ResponseEntity<ApiResponse<List<PurchaseOrderResponse>>> getSupplierPOs() {
        User user = getCurrentUser();
        Supplier s = supplierService.getOrCreateSupplierProfile(user);
        List<PurchaseOrderResponse> result = procurementService.getSupplierPOList(s.getId());
        ApiResponse<List<PurchaseOrderResponse>> response = new ApiResponse<>(200, "Supplier incoming Purchase Orders loaded", result);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<ApiResponse<PurchaseOrderResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        User user = getCurrentUser();
        PurchaseOrderResponse result = procurementService.updatePOStatus(id, status, user);
        ApiResponse<PurchaseOrderResponse> response = new ApiResponse<>(200, "Purchase Order status updated to: " + status, result);
        return ResponseEntity.ok(response);
    }
}

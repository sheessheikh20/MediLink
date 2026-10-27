package com.medilink.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.dto.OrderRequest;
import com.medilink.dto.OrderResponse;
import com.medilink.model.User;
import com.medilink.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody OrderRequest req) {
        User patient = getCurrentUser();
        OrderResponse result = orderService.createOrder(req, patient);
        ApiResponse<OrderResponse> response = new ApiResponse<>(200, "Order placed successfully", result);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/patient")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getPatientOrders() {
        User patient = getCurrentUser();
        List<OrderResponse> result = orderService.getPatientOrders(patient.getId());
        ApiResponse<List<OrderResponse>> response = new ApiResponse<>(200, "Patient orders loaded", result);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/pharmacy/{pharmacyId}")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getPharmacyOrders(
            @PathVariable Long pharmacyId) {
        List<OrderResponse> result = orderService.getPharmacyOrders(pharmacyId);
        ApiResponse<List<OrderResponse>> response = new ApiResponse<>(200, "Pharmacy orders loaded", result);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        User user = getCurrentUser();
        OrderResponse result = orderService.updateOrderStatus(id, status, user);
        ApiResponse<OrderResponse> response = new ApiResponse<>(200, "Order status updated to: " + status, result);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/delivery/pending")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getPendingDeliveries() {
        List<OrderResponse> result = orderService.getPendingDeliveryOrders();
        ApiResponse<List<OrderResponse>> response = new ApiResponse<>(200, "Pending delivery requests loaded", result);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/delivery/partner")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getPartnerDeliveries() {
        User partner = getCurrentUser();
        List<OrderResponse> result = orderService.getPartnerDeliveries(partner.getId());
        ApiResponse<List<OrderResponse>> response = new ApiResponse<>(200, "Active deliveries loaded", result);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/delivery/accept")
    public ResponseEntity<ApiResponse<OrderResponse>> acceptDelivery(
            @PathVariable Long id) {
        User partner = getCurrentUser();
        OrderResponse result = orderService.acceptDelivery(id, partner);
        ApiResponse<OrderResponse> response = new ApiResponse<>(200, "Order claimed by delivery partner", result);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/delivery/verify")
    public ResponseEntity<ApiResponse<OrderResponse>> verifyDelivery(
            @PathVariable Long id,
            @RequestParam String otp) {
        User partner = getCurrentUser();
        OrderResponse result = orderService.verifyDeliveryOtp(id, otp, partner);
        ApiResponse<OrderResponse> response = new ApiResponse<>(200, "OTP verified. Order successfully delivered.", result);
        return ResponseEntity.ok(response);
    }
}

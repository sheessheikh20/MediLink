package com.medilink.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.dto.SupplierProductRequest;
import com.medilink.dto.SupplierProductResponse;
import com.medilink.dto.SupplierRequest;
import com.medilink.dto.SupplierResponse;
import com.medilink.model.Supplier;
import com.medilink.model.SupplierProduct;
import com.medilink.model.User;
import com.medilink.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/suppliers")
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @GetMapping("/owner")
    public ResponseEntity<ApiResponse<SupplierResponse>> getProfile() {
        User user = getCurrentUser();
        Supplier s = supplierService.getOrCreateSupplierProfile(user);
        ApiResponse<SupplierResponse> response = new ApiResponse<>(200, "Supplier profile loaded", new SupplierResponse(s));
        return ResponseEntity.ok(response);
    }

    @PutMapping("/owner")
    public ResponseEntity<ApiResponse<SupplierResponse>> updateProfile(
            @Valid @RequestBody SupplierRequest req) {
        User user = getCurrentUser();
        Supplier s = supplierService.updateSupplierProfile(req, user);
        ApiResponse<SupplierResponse> response = new ApiResponse<>(200, "Supplier profile updated", new SupplierResponse(s));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<List<SupplierProductResponse>>> listProducts() {
        User user = getCurrentUser();
        Supplier s = supplierService.getOrCreateSupplierProfile(user);
        List<SupplierProduct> list = supplierService.listSupplierProducts(s.getId());
        List<SupplierProductResponse> mapped = list.stream()
                .map(SupplierProductResponse::new)
                .collect(Collectors.toList());
        ApiResponse<List<SupplierProductResponse>> response = new ApiResponse<>(200, "Supplier catalog products loaded", mapped);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/products")
    public ResponseEntity<ApiResponse<SupplierProductResponse>> addOrUpdateProduct(
            @Valid @RequestBody SupplierProductRequest req) {
        User user = getCurrentUser();
        SupplierProduct sp = supplierService.addOrUpdateProduct(req, user);
        ApiResponse<SupplierProductResponse> response = new ApiResponse<>(200, "Supplier product saved", new SupplierProductResponse(sp));
        return ResponseEntity.ok(response);
    }
}

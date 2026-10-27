package com.medilink.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.dto.InventoryRequest;
import com.medilink.dto.InventoryResponse;
import com.medilink.dto.PageResponse;
import com.medilink.model.Inventory;
import com.medilink.model.User;
import com.medilink.service.InventoryService;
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
@RequestMapping("/api/v1/pharmacies/{pharmacyId}/inventory")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @PostMapping
    public ResponseEntity<ApiResponse<InventoryResponse>> addStock(
            @PathVariable Long pharmacyId,
            @Valid @RequestBody InventoryRequest request) {
        User user = getCurrentUser();
        Inventory item = inventoryService.addStock(pharmacyId, request, user);
        ApiResponse<InventoryResponse> response = new ApiResponse<>(
                HttpStatus.CREATED.value(),
                "Inventory stock item recorded successfully",
                new InventoryResponse(item)
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<InventoryResponse>> updateStock(
            @PathVariable Long pharmacyId,
            @PathVariable Long id,
            @Valid @RequestBody InventoryRequest request) {
        User user = getCurrentUser();
        Inventory item = inventoryService.updateInventoryItem(pharmacyId, id, request, user);
        ApiResponse<InventoryResponse> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Inventory stock item updated successfully",
                new InventoryResponse(item)
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteStock(
            @PathVariable Long pharmacyId,
            @PathVariable Long id) {
        User user = getCurrentUser();
        inventoryService.deleteInventoryItem(pharmacyId, id, user);
        ApiResponse<String> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Inventory stock item deleted successfully",
                "DELETED"
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getInventory(
            @PathVariable Long pharmacyId,
            @RequestParam(required = false, defaultValue = "false") boolean raw,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        if (raw) {
            List<Inventory> list = inventoryService.getPharmacyInventoryRaw(pharmacyId);
            List<InventoryResponse> mapped = list.stream().map(InventoryResponse::new).collect(Collectors.toList());
            ApiResponse<List<InventoryResponse>> response = new ApiResponse<>(
                    HttpStatus.OK.value(),
                    "Store raw inventory items list fetched successfully",
                    mapped
            );
            return ResponseEntity.ok(response);
        } else {
            Page<Inventory> pageResult = inventoryService.getPharmacyInventory(pharmacyId, page, size);
            Page<InventoryResponse> mapped = pageResult.map(InventoryResponse::new);
            ApiResponse<PageResponse<InventoryResponse>> response = new ApiResponse<>(
                    HttpStatus.OK.value(),
                    "Store inventory search completed",
                    new PageResponse<>(mapped)
            );
            return ResponseEntity.ok(response);
        }
    }
}

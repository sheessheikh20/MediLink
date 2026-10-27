package com.medilink.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.dto.MedicineRequest;
import com.medilink.dto.MedicineResponse;
import com.medilink.dto.PageResponse;
import com.medilink.model.Medicine;
import com.medilink.service.MedicineService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/medicines")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    @PostMapping
    public ResponseEntity<ApiResponse<MedicineResponse>> createMedicine(
            @Valid @RequestBody MedicineRequest request) {
        Medicine medicine = medicineService.createMedicine(request);
        ApiResponse<MedicineResponse> response = new ApiResponse<>(
                HttpStatus.CREATED.value(),
                "Medicine catalog item added successfully",
                new MedicineResponse(medicine)
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MedicineResponse>> updateMedicine(
            @PathVariable Long id,
            @Valid @RequestBody MedicineRequest request) {
        Medicine medicine = medicineService.updateMedicine(id, request);
        ApiResponse<MedicineResponse> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Medicine catalog item updated successfully",
                new MedicineResponse(medicine)
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MedicineResponse>> getMedicineById(@PathVariable Long id) {
        Medicine medicine = medicineService.getMedicineById(id);
        ApiResponse<MedicineResponse> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Medicine details fetched successfully",
                new MedicineResponse(medicine)
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<MedicineResponse>>> searchCatalog(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<Medicine> pageResult;
        if (query != null && !query.trim().isEmpty()) {
            pageResult = medicineService.searchCatalog(query, page, size);
        } else {
            pageResult = medicineService.getCatalogList(page, size);
        }

        Page<MedicineResponse> mapped = pageResult.map(MedicineResponse::new);
        ApiResponse<PageResponse<MedicineResponse>> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Catalog query completed",
                new PageResponse<>(mapped)
        );
        return ResponseEntity.ok(response);
    }
}

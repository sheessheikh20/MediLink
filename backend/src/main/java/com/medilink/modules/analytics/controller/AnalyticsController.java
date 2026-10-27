package com.medilink.modules.analytics.controller;

import com.medilink.modules.analytics.dto.AdminAnalyticsResponse;
import com.medilink.modules.analytics.dto.OwnerAnalyticsResponse;
import com.medilink.modules.analytics.dto.SupplierAnalyticsResponse;
import com.medilink.modules.analytics.service.AnalyticsService;
import com.medilink.model.User;
import com.medilink.model.Pharmacy;
import com.medilink.model.Supplier;
import com.medilink.repository.PharmacyRepository;
import com.medilink.repository.SupplierRepository;
import com.medilink.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Analytics endpoints — all secured by role.
 * All aggregation is delegated to AnalyticsService (server-side SQL).
 */
@RestController
@RequestMapping("/api/v1/analytics")
@Tag(name = "Analytics", description = "Enterprise analytics endpoints for Admin, Owner, and Supplier roles")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final UserRepository userRepo;
    private final PharmacyRepository pharmacyRepo;
    private final SupplierRepository supplierRepo;

    public AnalyticsController(AnalyticsService analyticsService,
                                UserRepository userRepo,
                                PharmacyRepository pharmacyRepo,
                                SupplierRepository supplierRepo) {
        this.analyticsService = analyticsService;
        this.userRepo = userRepo;
        this.pharmacyRepo = pharmacyRepo;
        this.supplierRepo = supplierRepo;
    }

    // ── Admin ────────────────────────────────────────────────────────────────

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Platform-wide analytics for Admin",
               description = "Returns KPIs, monthly trends, status distributions, and leaderboards across the entire platform.")
    public ResponseEntity<AdminAnalyticsResponse> getAdminAnalytics() {
        return ResponseEntity.ok(analyticsService.getAdminAnalytics());
    }

    // ── Owner ────────────────────────────────────────────────────────────────

    @GetMapping("/owner")
    @PreAuthorize("hasRole('OWNER')")
    @Operation(summary = "Pharmacy-scoped analytics for Owner",
               description = "Returns order volume, revenue, inventory health, and reservation metrics for the authenticated owner's pharmacy.")
    public ResponseEntity<?> getOwnerAnalytics(Authentication auth) {
        User owner = userRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Pharmacy pharmacy = pharmacyRepo.findByOwnerId(owner.getId())
                .stream().findFirst()
                .orElse(null);

        if (pharmacy == null) {
            return ResponseEntity.ok(Map.of("message", "No pharmacy registered yet."));
        }

        return ResponseEntity.ok(analyticsService.getOwnerAnalytics(pharmacy.getId()));
    }

    // ── Supplier ─────────────────────────────────────────────────────────────

    @GetMapping("/supplier")
    @PreAuthorize("hasRole('SUPPLIER')")
    @Operation(summary = "Supplier-scoped analytics",
               description = "Returns purchase order volumes, procurement values, and product performance metrics for the authenticated supplier.")
    public ResponseEntity<?> getSupplierAnalytics(Authentication auth) {
        User user = userRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Supplier supplier = supplierRepo.findByOwnerId(user.getId())
                .orElse(null);

        if (supplier == null) {
            return ResponseEntity.ok(Map.of("message", "No supplier profile registered yet."));
        }

        return ResponseEntity.ok(analyticsService.getSupplierAnalytics(supplier.getId()));
    }
}

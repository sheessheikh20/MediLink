package com.medilink.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.model.Role;
import com.medilink.model.User;
import com.medilink.service.SuperAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class SuperAdminController {

    @Autowired
    private SuperAdminService superAdminService;

    @GetMapping("/platform/kpis")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPlatformKpis() {
        Map<String, Object> kpis = superAdminService.getPlatformKpis();
        return ResponseEntity.ok(new ApiResponse<>(200, "Platform KPIs fetched", kpis));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        List<User> users = superAdminService.getAllUsers();
        return ResponseEntity.ok(new ApiResponse<>(200, "All users retrieved", users));
    }

    @PutMapping("/users/{userId}/ban")
    public ResponseEntity<ApiResponse<User>> toggleUserBan(
            @PathVariable Long userId,
            @RequestParam boolean ban) {
        User updated = superAdminService.toggleUserBan(userId, ban);
        return ResponseEntity.ok(new ApiResponse<>(200, "User ban status updated", updated));
    }

    @PutMapping("/users/{userId}/verify")
    public ResponseEntity<ApiResponse<User>> toggleUserVerify(
            @PathVariable Long userId,
            @RequestParam boolean verify) {
        User updated = superAdminService.toggleUserVerify(userId, verify);
        return ResponseEntity.ok(new ApiResponse<>(200, "User verification status updated", updated));
    }

    @PutMapping("/users/{userId}/role")
    public ResponseEntity<ApiResponse<User>> updateUserRole(
            @PathVariable Long userId,
            @RequestBody Map<String, String> payload) {
        Role role = Role.valueOf(payload.get("role").toUpperCase());
        User updated = superAdminService.updateUserRole(userId, role);
        return ResponseEntity.ok(new ApiResponse<>(200, "User role updated", updated));
    }

    @PostMapping("/users/{userId}/reset-password")
    public ResponseEntity<ApiResponse<String>> resetUserPassword(
            @PathVariable Long userId,
            @RequestBody Map<String, String> payload) {
        String newPassword = payload.get("newPassword");
        superAdminService.resetUserPassword(userId, newPassword);
        return ResponseEntity.ok(new ApiResponse<>(200, "Password reset successfully", "SUCCESS"));
    }
}

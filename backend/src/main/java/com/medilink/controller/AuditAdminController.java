package com.medilink.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.exception.ResourceNotFoundException;
import com.medilink.model.AuditLog;
import com.medilink.model.User;
import com.medilink.repository.AuditLogRepository;
import com.medilink.repository.RefreshTokenRepository;
import com.medilink.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/audit")
@PreAuthorize("hasRole('ADMIN')")
public class AuditAdminController {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAllAuditLogs() {
        List<AuditLog> logs = auditLogRepository.findAllByOrderByCreatedAtDesc();
        return ResponseEntity.ok(new ApiResponse<>(200, "Audit logs retrieved", logs));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getUserAuditLogs(@PathVariable Long userId) {
        List<AuditLog> logs = auditLogRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return ResponseEntity.ok(new ApiResponse<>(200, "User audit logs retrieved", logs));
    }

    @DeleteMapping("/sessions/revoke/user/{userId}")
    public ResponseEntity<ApiResponse<String>> revokeUserSessions(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        refreshTokenRepository.deleteByUser(user);
        return ResponseEntity.ok(new ApiResponse<>(200, "User active sessions revoked", "SUCCESS"));
    }
}

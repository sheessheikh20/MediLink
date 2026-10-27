package com.medilink.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.model.SystemConfig;
import com.medilink.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/config")
@PreAuthorize("hasRole('ADMIN')")
public class SystemConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<SystemConfig>>> getAllConfigs() {
        List<SystemConfig> list = systemConfigService.getAllConfigs();
        return ResponseEntity.ok(new ApiResponse<>(200, "System configurations fetched", list));
    }

    @PutMapping("/{key}")
    public ResponseEntity<ApiResponse<SystemConfig>> updateConfig(
            @PathVariable String key,
            @RequestBody Map<String, String> payload) {
        String newValue = payload.get("value");
        SystemConfig updated = systemConfigService.updateConfig(key, newValue);
        return ResponseEntity.ok(new ApiResponse<>(200, "System configuration updated", updated));
    }
}

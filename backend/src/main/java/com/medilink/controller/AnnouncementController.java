package com.medilink.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.model.Announcement;
import com.medilink.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/announcements")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<Announcement>>> getActiveAnnouncements() {
        List<Announcement> list = announcementService.getActiveAnnouncements();
        return ResponseEntity.ok(new ApiResponse<>(200, "Active announcements fetched", list));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<Announcement>>> getAllAnnouncements() {
        List<Announcement> list = announcementService.getAllAnnouncements();
        return ResponseEntity.ok(new ApiResponse<>(200, "All announcements fetched", list));
    }

    @PostMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Announcement>> createAnnouncement(@RequestBody Map<String, Object> payload) {
        String title = (String) payload.get("title");
        String content = (String) payload.get("content");
        String type = (String) payload.getOrDefault("type", "INFO");
        String targetRole = (String) payload.getOrDefault("targetRole", "ALL");

        Announcement announcement = announcementService.createAnnouncement(
                title, content, type, targetRole, LocalDateTime.now().plusDays(7)
        );
        return ResponseEntity.ok(new ApiResponse<>(200, "Announcement created successfully", announcement));
    }

    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return ResponseEntity.ok(new ApiResponse<>(200, "Announcement deleted successfully", "SUCCESS"));
    }
}

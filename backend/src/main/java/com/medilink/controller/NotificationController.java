package com.medilink.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.dto.NotificationResponse;
import com.medilink.model.Notification;
import com.medilink.model.User;
import com.medilink.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotifications() {
        User user = getCurrentUser();
        List<Notification> list = notificationService.getNotificationsForUser(user.getId());
        List<NotificationResponse> mapped = list.stream()
                .map(NotificationResponse::new)
                .collect(Collectors.toList());
        ApiResponse<List<NotificationResponse>> response = new ApiResponse<>(
                200,
                "Notifications list fetched successfully",
                mapped
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount() {
        User user = getCurrentUser();
        long count = notificationService.getUnreadCount(user.getId());
        return ResponseEntity.ok(new ApiResponse<>(200, "Unread count fetched", count));
    }

    @PutMapping("/mark-all-read")
    public ResponseEntity<ApiResponse<String>> markAllAsRead() {
        User user = getCurrentUser();
        notificationService.markAllAsRead(user.getId());
        return ResponseEntity.ok(new ApiResponse<>(200, "All notifications marked as read", "SUCCESS"));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<ApiResponse<String>> markAsRead(@PathVariable Long id) {
        User user = getCurrentUser();
        notificationService.markAsRead(id, user);
        ApiResponse<String> response = new ApiResponse<>(
                200,
                "Notification marked as read successfully",
                "SUCCESS"
        );
        return ResponseEntity.ok(response);
    }
}

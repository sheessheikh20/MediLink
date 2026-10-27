package com.medilink.service;

import com.medilink.exception.ResourceNotFoundException;
import com.medilink.exception.UnauthorizedException;
import com.medilink.model.Notification;
import com.medilink.model.User;
import com.medilink.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public List<Notification> getNotificationsForUser(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> unread = notificationRepository.findByUserIdAndIsReadFalse(userId);
        for (Notification n : unread) {
            n.setIsRead(true);
        }
        notificationRepository.saveAll(unread);
    }

    @Transactional
    public Notification createNotification(User user, String title, String message, String type) {
        Notification notification = new Notification(user, title, message, type);
        return notificationRepository.save(notification);
    }

    @Transactional
    public void markAsRead(Long notificationId, User user) {
        Notification alert = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification alert not found"));

        if (!alert.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("Unauthorized access to notification");
        }

        alert.setIsRead(true);
        notificationRepository.save(alert);
    }
}

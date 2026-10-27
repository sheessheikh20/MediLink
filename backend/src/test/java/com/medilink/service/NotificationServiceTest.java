package com.medilink.service;

import com.medilink.model.Notification;
import com.medilink.model.Role;
import com.medilink.model.User;
import com.medilink.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private User testUser;
    private Notification testNotification;

    @BeforeEach
    void setUp() {
        testUser = new User("John Doe", "john@medilink.com", "hash", "555-0100", Role.PATIENT);
        testUser.setId(1L);

        testNotification = new Notification(testUser, "Order Placed", "Order #1 created", "INFO");
        testNotification.setId(10L);
    }

    @Test
    void testGetUnreadCount() {
        when(notificationRepository.countByUserIdAndIsReadFalse(1L)).thenReturn(3L);

        long count = notificationService.getUnreadCount(1L);

        assertEquals(3L, count);
        verify(notificationRepository, times(1)).countByUserIdAndIsReadFalse(1L);
    }

    @Test
    void testCreateNotification() {
        when(notificationRepository.save(any(Notification.class))).thenReturn(testNotification);

        Notification created = notificationService.createNotification(testUser, "Order Placed", "Order #1 created", "INFO");

        assertNotNull(created);
        assertEquals("Order Placed", created.getTitle());
        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    @Test
    void testMarkAsRead() {
        when(notificationRepository.findById(10L)).thenReturn(Optional.of(testNotification));

        notificationService.markAsRead(10L, testUser);

        assertTrue(testNotification.getIsRead());
        verify(notificationRepository, times(1)).save(testNotification);
    }
}

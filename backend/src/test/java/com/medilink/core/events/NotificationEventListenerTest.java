package com.medilink.core.events;

import com.medilink.model.Notification;
import com.medilink.model.Role;
import com.medilink.model.User;
import com.medilink.repository.UserRepository;
import com.medilink.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NotificationEventListenerTest {

    @Mock
    private NotificationService notificationService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NotificationEventListener listener;

    private User patient;

    @BeforeEach
    void setUp() {
        patient = new User("John Patient", "patient@medilink.com", "hash", "555-0011", Role.PATIENT);
        patient.setId(5L);
    }

    @Test
    void testHandleOrderPlaced() {
        when(userRepository.findById(5L)).thenReturn(Optional.of(patient));

        OrderPlacedEvent event = new OrderPlacedEvent(5L, 100L, 5L, 1L, new BigDecimal("49.99"), "UPI", "PAID");
        listener.handleOrderPlaced(event);

        verify(notificationService, times(1)).createNotification(
                eq(patient),
                contains("Order Placed #100"),
                contains("$49.99"),
                eq("INFO")
        );
    }

    @Test
    void testHandleLabReportUploaded() {
        when(userRepository.findById(5L)).thenReturn(Optional.of(patient));

        LabReportUploadedEvent event = new LabReportUploadedEvent(1L, 50L, 20L, 5L, 2L, "Complete Blood Count", "http://report.pdf", "Normal");
        listener.handleLabReportUploaded(event);

        verify(notificationService, times(1)).createNotification(
                eq(patient),
                eq("Lab Report Ready"),
                contains("Complete Blood Count"),
                eq("ALERT")
        );
    }
}

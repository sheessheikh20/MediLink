package com.medilink.core.events;

import com.medilink.repository.UserRepository;
import com.medilink.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationEventListener {

    private static final Logger logger = LoggerFactory.getLogger(NotificationEventListener.class);

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderPlaced(OrderPlacedEvent event) {
        logger.info("Handling OrderPlacedEvent for order ID {}", event.getOrderId());
        if (event.getPatientId() != null) {
            userRepository.findById(event.getPatientId()).ifPresent(user -> {
                notificationService.createNotification(
                        user,
                        "Order Placed #" + event.getOrderId(),
                        "Your order with total $" + event.getTotalAmount() + " has been placed successfully.",
                        "INFO"
                );
            });
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleLabBookingCreated(LabBookingCreatedEvent event) {
        logger.info("Handling LabBookingCreatedEvent for booking ID {}", event.getBookingId());
        if (event.getPatientId() != null) {
            userRepository.findById(event.getPatientId()).ifPresent(user -> {
                notificationService.createNotification(
                        user,
                        "Lab Test Booked",
                        "Your lab test booking #" + event.getBookingId() + " has been scheduled.",
                        "BOOKING"
                );
            });
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleLabReportUploaded(LabReportUploadedEvent event) {
        logger.info("Handling LabReportUploadedEvent for booking ID {}", event.getBookingId());
        if (event.getPatientId() != null) {
            userRepository.findById(event.getPatientId()).ifPresent(user -> {
                notificationService.createNotification(
                        user,
                        "Lab Report Ready",
                        "Your diagnostic test report for " + event.getTestName() + " is now available for download.",
                        "ALERT"
                );
            });
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleTransferRequested(TransferRequestedEvent event) {
        logger.info("Handling TransferRequestedEvent for transfer ID {}", event.getTransferId());
        if (event.getPatientId() != null) {
            userRepository.findById(event.getPatientId()).ifPresent(user -> {
                notificationService.createNotification(
                        user,
                        "Medicine Transfer Request",
                        "Inter-pharmacy stock transfer request #" + event.getTransferId() + " has been initiated.",
                        "ALERT"
                );
            });
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleInventoryLow(InventoryLowEvent event) {
        logger.info("Handling InventoryLowEvent for medicine ID {}", event.getMedicineId());
        if (event.getActorId() != null) {
            userRepository.findById(event.getActorId()).ifPresent(user -> {
                notificationService.createNotification(
                        user,
                        "Low Stock Alert",
                        "Item stock for Medicine #" + event.getMedicineId() + " is below threshold (" + event.getQuantity() + " remaining).",
                        "ALERT"
                );
            });
        }
    }
}

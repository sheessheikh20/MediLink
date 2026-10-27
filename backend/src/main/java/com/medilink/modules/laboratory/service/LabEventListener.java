package com.medilink.modules.laboratory.service;

import com.medilink.model.Notification;
import com.medilink.model.User;
import com.medilink.core.events.LabBookingCreatedEvent;
import com.medilink.core.events.LabReportUploadedEvent;
import com.medilink.modules.laboratory.model.Lab;
import com.medilink.modules.laboratory.repository.LabRepository;
import com.medilink.repository.NotificationRepository;
import com.medilink.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.stereotype.Component;

@Component
public class LabEventListener {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LabRepository labRepository;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleLabBookingCreated(LabBookingCreatedEvent event) {
        User patient = userRepository.findById(event.getPatientId()).orElse(null);
        if (patient == null) return;

        // Notify patient
        Notification patientNotification = new Notification(
                patient,
                "Lab Test Booked",
                "Your booking for " + event.getTestName() + " at " + event.getLabName() + " is confirmed for " + event.getScheduledDate() + ".",
                "SYSTEM"
        );
        notificationRepository.save(patientNotification);

        // Notify lab owner
        Lab lab = labRepository.findById(event.getLabId()).orElse(null);
        if (lab != null && lab.getOwner() != null) {
            Notification ownerNotification = new Notification(
                    lab.getOwner(),
                    "New Test Booking Received",
                    "Patient " + patient.getName() + " has booked " + event.getTestName() + " for " + event.getScheduledDate() + ".",
                    "ALERT"
            );
            notificationRepository.save(ownerNotification);
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleLabReportUploaded(LabReportUploadedEvent event) {
        User patient = userRepository.findById(event.getPatientId()).orElse(null);
        if (patient == null) return;

        // Notify patient
        Notification patientNotification = new Notification(
                patient,
                "Lab Test Report Available",
                "Your test report for " + event.getTestName() + " is now uploaded and ready for download.",
                "SYSTEM"
        );
        notificationRepository.save(patientNotification);
    }
}

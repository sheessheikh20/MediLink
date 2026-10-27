package com.medilink.core.events;

import java.time.LocalDateTime;

public class LabBookingCreatedEvent extends DomainEvent {

    private final Long bookingId;
    private final Long patientId;
    private final Long labId;
    private final String labName;
    private final Long testId;
    private final String testName;
    private final LocalDateTime scheduledDate;

    public LabBookingCreatedEvent(Long actorId, Long bookingId, Long patientId, Long labId, String labName, Long testId, String testName, LocalDateTime scheduledDate) {
        super(actorId);
        this.bookingId = bookingId;
        this.patientId = patientId;
        this.labId = labId;
        this.labName = labName;
        this.testId = testId;
        this.testName = testName;
        this.scheduledDate = scheduledDate;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public Long getLabId() {
        return labId;
    }

    public String getLabName() {
        return labName;
    }

    public Long getTestId() {
        return testId;
    }

    public String getTestName() {
        return testName;
    }

    public LocalDateTime getScheduledDate() {
        return scheduledDate;
    }
}

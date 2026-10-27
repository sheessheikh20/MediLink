package com.medilink.core.events;

public class LabReportUploadedEvent extends DomainEvent {

    private final Long reportId;
    private final Long bookingId;
    private final Long patientId;
    private final Long labId;
    private final String testName;
    private final String reportUrl;
    private final String notes;

    public LabReportUploadedEvent(Long actorId, Long reportId, Long bookingId, Long patientId, Long labId, String testName, String reportUrl, String notes) {
        super(actorId);
        this.reportId = reportId;
        this.bookingId = bookingId;
        this.patientId = patientId;
        this.labId = labId;
        this.testName = testName;
        this.reportUrl = reportUrl;
        this.notes = notes;
    }

    public Long getReportId() {
        return reportId;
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

    public String getTestName() {
        return testName;
    }

    public String getReportUrl() {
        return reportUrl;
    }

    public String getNotes() {
        return notes;
    }
}

package com.medilink.modules.laboratory.dto;

import com.medilink.modules.laboratory.model.LabBooking;
import com.medilink.modules.laboratory.model.LabReport;
import java.time.LocalDateTime;

public class LabBookingResponse {
    private Long id;
    private String status;
    private LocalDateTime scheduledDate;
    private Boolean isHomeCollection;
    private String collectionAddress;
    private LocalDateTime sampleCollectedAt;
    private LocalDateTime createdAt;

    // Lab Info
    private Long labId;
    private String labName;
    private String labAddress;
    private String labContact;

    // Test Info
    private Long testId;
    private String testName;
    private String testCategory;
    private java.math.BigDecimal testPrice;

    // Patient Info
    private Long patientId;
    private String patientName;
    private String patientEmail;

    // Report Info
    private String reportUrl;
    private String reportNotes;
    private LocalDateTime reportUploadedAt;

    public LabBookingResponse() {}

    public LabBookingResponse(LabBooking booking, LabReport report) {
        this.id = booking.getId();
        this.status = booking.getStatus();
        this.scheduledDate = booking.getScheduledDate();
        this.isHomeCollection = booking.getIsHomeCollection();
        this.collectionAddress = booking.getCollectionAddress();
        this.sampleCollectedAt = booking.getSampleCollectedAt();
        this.createdAt = booking.getCreatedAt();

        if (booking.getLab() != null) {
            this.labId = booking.getLab().getId();
            this.labName = booking.getLab().getName();
            this.labAddress = booking.getLab().getAddress();
            this.labContact = booking.getLab().getContactNumber();
        }

        if (booking.getLabTest() != null) {
            this.testId = booking.getLabTest().getId();
            this.testName = booking.getLabTest().getName();
            this.testCategory = booking.getLabTest().getCategory();
            this.testPrice = booking.getLabTest().getPrice();
        }

        if (booking.getPatient() != null) {
            this.patientId = booking.getPatient().getId();
            this.patientName = booking.getPatient().getName();
            this.patientEmail = booking.getPatient().getEmail();
        }

        if (report != null) {
            this.reportUrl = report.getReportUrl();
            this.reportNotes = report.getNotes();
            this.reportUploadedAt = report.getUploadedAt();
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(LocalDateTime d) { this.scheduledDate = d; }

    public Boolean getIsHomeCollection() { return isHomeCollection; }
    public void setIsHomeCollection(Boolean h) { this.isHomeCollection = h; }

    public String getCollectionAddress() { return collectionAddress; }
    public void setCollectionAddress(String c) { this.collectionAddress = c; }

    public LocalDateTime getSampleCollectedAt() { return sampleCollectedAt; }
    public void setSampleCollectedAt(LocalDateTime s) { this.sampleCollectedAt = s; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime c) { this.createdAt = c; }

    public Long getLabId() { return labId; }
    public void setLabId(Long id) { this.labId = id; }

    public String getLabName() { return labName; }
    public void setLabName(String n) { this.labName = n; }

    public String getLabAddress() { return labAddress; }
    public void setLabAddress(String a) { this.labAddress = a; }

    public String getLabContact() { return labContact; }
    public void setLabContact(String c) { this.labContact = c; }

    public Long getTestId() { return testId; }
    public void setTestId(Long id) { this.testId = id; }

    public String getTestName() { return testName; }
    public void setTestName(String n) { this.testName = n; }

    public String getTestCategory() { return testCategory; }
    public void setTestCategory(String c) { this.testCategory = c; }

    public java.math.BigDecimal getTestPrice() { return testPrice; }
    public void setTestPrice(java.math.BigDecimal p) { this.testPrice = p; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long id) { this.patientId = id; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String n) { this.patientName = n; }

    public String getPatientEmail() { return patientEmail; }
    public void setPatientEmail(String e) { this.patientEmail = e; }

    public String getReportUrl() { return reportUrl; }
    public void setReportUrl(String u) { this.reportUrl = u; }

    public String getReportNotes() { return reportNotes; }
    public void setReportNotes(String n) { this.reportNotes = n; }

    public LocalDateTime getReportUploadedAt() { return reportUploadedAt; }
    public void setReportUploadedAt(LocalDateTime u) { this.reportUploadedAt = u; }
}

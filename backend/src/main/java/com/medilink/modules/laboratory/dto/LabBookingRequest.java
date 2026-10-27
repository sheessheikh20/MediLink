package com.medilink.modules.laboratory.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class LabBookingRequest {

    @NotNull(message = "Lab ID is required")
    private Long labId;

    @NotNull(message = "Test ID is required")
    private Long testId;

    @NotNull(message = "Scheduled date is required")
    @Future(message = "Scheduled date must be in the future")
    private LocalDateTime scheduledDate;

    private Boolean isHomeCollection = false;

    private String collectionAddress;

    public LabBookingRequest() {}

    public Long getLabId() { return labId; }
    public void setLabId(Long labId) { this.labId = labId; }

    public Long getTestId() { return testId; }
    public void setTestId(Long testId) { this.testId = testId; }

    public LocalDateTime getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(LocalDateTime scheduledDate) { this.scheduledDate = scheduledDate; }

    public Boolean getIsHomeCollection() { return isHomeCollection; }
    public void setIsHomeCollection(Boolean isHomeCollection) { this.isHomeCollection = isHomeCollection; }

    public String getCollectionAddress() { return collectionAddress; }
    public void setCollectionAddress(String collectionAddress) { this.collectionAddress = collectionAddress; }
}

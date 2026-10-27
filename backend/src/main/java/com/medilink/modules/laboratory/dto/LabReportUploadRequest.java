package com.medilink.modules.laboratory.dto;

import jakarta.validation.constraints.NotBlank;

public class LabReportUploadRequest {

    @NotBlank(message = "Report URL is required")
    private String reportUrl;

    private String notes;

    public LabReportUploadRequest() {}

    public String getReportUrl() { return reportUrl; }
    public void setReportUrl(String reportUrl) { this.reportUrl = reportUrl; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}

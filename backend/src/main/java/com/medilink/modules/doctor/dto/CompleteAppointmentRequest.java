package com.medilink.modules.doctor.dto;

import jakarta.validation.constraints.NotBlank;

public class CompleteAppointmentRequest {
    @NotBlank(message = "Consultation notes are required")
    private String notes;

    public CompleteAppointmentRequest() {}

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}

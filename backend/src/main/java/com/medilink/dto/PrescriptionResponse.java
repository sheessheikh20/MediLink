package com.medilink.dto;

import com.medilink.model.Prescription;
import java.time.LocalDateTime;
import java.util.List;

public class PrescriptionResponse {
    private Long id;
    private UserResponse patient;
    private String doctorName;
    private String fileName;
    private String status;
    private String extractedText;
    private String aiReport;
    private LocalDateTime createdAt;
    private List<PrescriptionItemResponse> items;

    public PrescriptionResponse() {}

    public PrescriptionResponse(Prescription prescription, List<PrescriptionItemResponse> items) {
        this.id = prescription.getId();
        this.doctorName = prescription.getDoctorName();
        this.fileName = prescription.getFileName();
        this.status = prescription.getStatus();
        this.extractedText = prescription.getExtractedText();
        this.aiReport = prescription.getAiReport();
        this.createdAt = prescription.getCreatedAt();
        this.items = items;
        if (prescription.getPatient() != null) {
            this.patient = new UserResponse(prescription.getPatient());
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public UserResponse getPatient() { return patient; }
    public void setPatient(UserResponse patient) { this.patient = patient; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getExtractedText() { return extractedText; }
    public void setExtractedText(String extractedText) { this.extractedText = extractedText; }

    public String getAiReport() { return aiReport; }
    public void setAiReport(String aiReport) { this.aiReport = aiReport; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<PrescriptionItemResponse> getItems() { return items; }
    public void setItems(List<PrescriptionItemResponse> items) { this.items = items; }
}

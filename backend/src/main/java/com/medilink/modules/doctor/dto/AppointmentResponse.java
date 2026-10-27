package com.medilink.modules.doctor.dto;

import com.medilink.modules.doctor.model.Appointment;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AppointmentResponse {
    private Long id;
    private String status;
    private LocalDateTime scheduledAt;
    private BigDecimal consultationFee;
    private String notes;
    private String chiefComplaint;
    private Boolean isTeleconsult;
    private Long digitalPrescriptionId;
    private LocalDateTime createdAt;

    // Doctor info
    private Long doctorId;
    private String doctorName;
    private String doctorEmail;
    private String specialization;

    // Patient info
    private Long patientId;
    private String patientName;
    private String patientEmail;

    public AppointmentResponse() {}

    public AppointmentResponse(Appointment a) {
        this.id = a.getId();
        this.status = a.getStatus();
        this.scheduledAt = a.getScheduledAt();
        this.consultationFee = a.getConsultationFee();
        this.notes = a.getNotes();
        this.chiefComplaint = a.getChiefComplaint();
        this.isTeleconsult = a.getIsTeleconsult();
        this.digitalPrescriptionId = a.getDigitalPrescriptionId();
        this.createdAt = a.getCreatedAt();
        if (a.getDoctor() != null) {
            this.doctorId = a.getDoctor().getId();
            this.doctorName = a.getDoctor().getName();
            this.doctorEmail = a.getDoctor().getEmail();
        }
        if (a.getPatient() != null) {
            this.patientId = a.getPatient().getId();
            this.patientName = a.getPatient().getName();
            this.patientEmail = a.getPatient().getEmail();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    public BigDecimal getConsultationFee() { return consultationFee; }
    public void setConsultationFee(BigDecimal consultationFee) { this.consultationFee = consultationFee; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getChiefComplaint() { return chiefComplaint; }
    public void setChiefComplaint(String chiefComplaint) { this.chiefComplaint = chiefComplaint; }
    public Boolean getIsTeleconsult() { return isTeleconsult; }
    public void setIsTeleconsult(Boolean isTeleconsult) { this.isTeleconsult = isTeleconsult; }
    public Long getDigitalPrescriptionId() { return digitalPrescriptionId; }
    public void setDigitalPrescriptionId(Long id) { this.digitalPrescriptionId = id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public String getDoctorEmail() { return doctorEmail; }
    public void setDoctorEmail(String doctorEmail) { this.doctorEmail = doctorEmail; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getPatientEmail() { return patientEmail; }
    public void setPatientEmail(String patientEmail) { this.patientEmail = patientEmail; }
}

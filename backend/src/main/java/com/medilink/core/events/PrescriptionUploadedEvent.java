package com.medilink.core.events;

public class PrescriptionUploadedEvent extends DomainEvent {

    private final Long prescriptionId;
    private final Long patientId;
    private final String fileName;

    public PrescriptionUploadedEvent(Long actorId, Long prescriptionId, Long patientId, String fileName) {
        super(actorId);
        this.prescriptionId = prescriptionId;
        this.patientId = patientId;
        this.fileName = fileName;
    }

    public Long getPrescriptionId() {
        return prescriptionId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public String getFileName() {
        return fileName;
    }
}

package com.medilink.core.events;

public class PrescriptionApprovedEvent extends DomainEvent {

    private final Long prescriptionId;
    private final Long patientId;
    private final Long pharmacistId;

    public PrescriptionApprovedEvent(Long actorId, Long prescriptionId, Long patientId, Long pharmacistId) {
        super(actorId);
        this.prescriptionId = prescriptionId;
        this.patientId = patientId;
        this.pharmacistId = pharmacistId;
    }

    public Long getPrescriptionId() {
        return prescriptionId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public Long getPharmacistId() {
        return pharmacistId;
    }
}

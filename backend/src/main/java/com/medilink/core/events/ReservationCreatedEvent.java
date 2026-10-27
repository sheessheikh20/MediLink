package com.medilink.core.events;

import java.time.LocalDateTime;

public class ReservationCreatedEvent extends DomainEvent {

    private final Long reservationId;
    private final Long patientId;
    private final Long pharmacyId;
    private final String qrCodeToken;
    private final LocalDateTime expiresAt;

    public ReservationCreatedEvent(Long actorId, Long reservationId, Long patientId, Long pharmacyId, String qrCodeToken, LocalDateTime expiresAt) {
        super(actorId);
        this.reservationId = reservationId;
        this.patientId = patientId;
        this.pharmacyId = pharmacyId;
        this.qrCodeToken = qrCodeToken;
        this.expiresAt = expiresAt;
    }

    public Long getReservationId() {
        return reservationId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public Long getPharmacyId() {
        return pharmacyId;
    }

    public String getQrCodeToken() {
        return qrCodeToken;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
}

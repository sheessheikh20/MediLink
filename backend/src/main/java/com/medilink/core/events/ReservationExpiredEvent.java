package com.medilink.core.events;

public class ReservationExpiredEvent extends DomainEvent {

    private final Long reservationId;
    private final Long patientId;
    private final String qrCodeToken;

    public ReservationExpiredEvent(Long actorId, Long reservationId, Long patientId, String qrCodeToken) {
        super(actorId);
        this.reservationId = reservationId;
        this.patientId = patientId;
        this.qrCodeToken = qrCodeToken;
    }

    public Long getReservationId() {
        return reservationId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public String getQrCodeToken() {
        return qrCodeToken;
    }
}

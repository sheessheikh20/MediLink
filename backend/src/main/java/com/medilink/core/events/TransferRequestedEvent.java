package com.medilink.core.events;

public class TransferRequestedEvent extends DomainEvent {

    private final Long transferId;
    private final Long requestingPharmacyId;
    private final Long fulfillmentPharmacyId;
    private final Long patientId;

    public TransferRequestedEvent(Long actorId, Long transferId, Long requestingPharmacyId, Long fulfillmentPharmacyId, Long patientId) {
        super(actorId);
        this.transferId = transferId;
        this.requestingPharmacyId = requestingPharmacyId;
        this.fulfillmentPharmacyId = fulfillmentPharmacyId;
        this.patientId = patientId;
    }

    public Long getTransferId() {
        return transferId;
    }

    public Long getRequestingPharmacyId() {
        return requestingPharmacyId;
    }

    public Long getFulfillmentPharmacyId() {
        return fulfillmentPharmacyId;
    }

    public Long getPatientId() {
        return patientId;
    }
}

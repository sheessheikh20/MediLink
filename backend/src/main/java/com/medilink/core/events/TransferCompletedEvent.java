package com.medilink.core.events;

public class TransferCompletedEvent extends DomainEvent {

    private final Long transferId;
    private final Long requestingPharmacyId;
    private final Long fulfillmentPharmacyId;
    private final String status;

    public TransferCompletedEvent(Long actorId, Long transferId, Long requestingPharmacyId, Long fulfillmentPharmacyId, String status) {
        super(actorId);
        this.transferId = transferId;
        this.requestingPharmacyId = requestingPharmacyId;
        this.fulfillmentPharmacyId = fulfillmentPharmacyId;
        this.status = status;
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

    public String getStatus() {
        return status;
    }
}

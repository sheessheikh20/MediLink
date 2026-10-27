package com.medilink.core.events;

public class InventoryUpdatedEvent extends DomainEvent {

    private final Long inventoryId;
    private final Long pharmacyId;
    private final Long medicineId;
    private final Integer quantity;

    public InventoryUpdatedEvent(Long actorId, Long inventoryId, Long pharmacyId, Long medicineId, Integer quantity) {
        super(actorId);
        this.inventoryId = inventoryId;
        this.pharmacyId = pharmacyId;
        this.medicineId = medicineId;
        this.quantity = quantity;
    }

    public Long getInventoryId() {
        return inventoryId;
    }

    public Long getPharmacyId() {
        return pharmacyId;
    }

    public Long getMedicineId() {
        return medicineId;
    }

    public Integer getQuantity() {
        return quantity;
    }
}

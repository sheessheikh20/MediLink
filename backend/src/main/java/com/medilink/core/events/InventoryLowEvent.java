package com.medilink.core.events;

public class InventoryLowEvent extends DomainEvent {

    private final Long inventoryId;
    private final Long pharmacyId;
    private final Long medicineId;
    private final Integer quantity;
    private final Integer threshold;

    public InventoryLowEvent(Long actorId, Long inventoryId, Long pharmacyId, Long medicineId, Integer quantity, Integer threshold) {
        super(actorId);
        this.inventoryId = inventoryId;
        this.pharmacyId = pharmacyId;
        this.medicineId = medicineId;
        this.quantity = quantity;
        this.threshold = threshold;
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

    public Integer getThreshold() {
        return threshold;
    }
}

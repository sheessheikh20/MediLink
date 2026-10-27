package com.medilink.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class TransferRequestDto {
    @NotNull(message = "Requesting pharmacy ID is required")
    private Long requestingPharmacyId;

    @NotNull(message = "Medicine ID is required")
    private Long medicineId;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    private Integer quantity;

    public TransferRequestDto() {}

    public Long getRequestingPharmacyId() { return requestingPharmacyId; }
    public void setRequestingPharmacyId(Long requestingPharmacyId) { this.requestingPharmacyId = requestingPharmacyId; }

    public Long getMedicineId() { return medicineId; }
    public void setMedicineId(Long medicineId) { this.medicineId = medicineId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}

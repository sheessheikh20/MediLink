package com.medilink.dto;

import com.medilink.model.MedicineTransferRequest;
import com.medilink.model.TransferItem;
import java.time.LocalDateTime;
import java.util.List;

public class TransferRequestResponse {
    private Long id;
    private String status;
    private String pickupOtp;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private Long requestingPharmacyId;
    private String requestingPharmacyName;
    private Long fulfillmentPharmacyId;
    private String fulfillmentPharmacyName;
    private Long patientId;
    private String patientName;
    private List<TransferItemDto> items;

    public TransferRequestResponse() {}

    public TransferRequestResponse(MedicineTransferRequest r, List<TransferItemDto> items) {
        this.id = r.getId();
        this.status = r.getStatus();
        this.pickupOtp = r.getPickupOtp();
        this.expiresAt = r.getExpiresAt();
        this.createdAt = r.getCreatedAt();
        this.items = items;
        if (r.getRequestingPharmacy() != null) {
            this.requestingPharmacyId = r.getRequestingPharmacy().getId();
            this.requestingPharmacyName = r.getRequestingPharmacy().getName();
        }
        if (r.getFulfillmentPharmacy() != null) {
            this.fulfillmentPharmacyId = r.getFulfillmentPharmacy().getId();
            this.fulfillmentPharmacyName = r.getFulfillmentPharmacy().getName();
        }
        if (r.getPatient() != null) {
            this.patientId = r.getPatient().getId();
            this.patientName = r.getPatient().getName();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPickupOtp() { return pickupOtp; }
    public void setPickupOtp(String pickupOtp) { this.pickupOtp = pickupOtp; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Long getRequestingPharmacyId() { return requestingPharmacyId; }
    public void setRequestingPharmacyId(Long id) { this.requestingPharmacyId = id; }
    public String getRequestingPharmacyName() { return requestingPharmacyName; }
    public void setRequestingPharmacyName(String n) { this.requestingPharmacyName = n; }
    public Long getFulfillmentPharmacyId() { return fulfillmentPharmacyId; }
    public void setFulfillmentPharmacyId(Long id) { this.fulfillmentPharmacyId = id; }
    public String getFulfillmentPharmacyName() { return fulfillmentPharmacyName; }
    public void setFulfillmentPharmacyName(String n) { this.fulfillmentPharmacyName = n; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long id) { this.patientId = id; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String n) { this.patientName = n; }
    public List<TransferItemDto> getItems() { return items; }
    public void setItems(List<TransferItemDto> items) { this.items = items; }

    public static class TransferItemDto {
        private Long medicineId;
        private String medicineName;
        private Integer quantity;

        public TransferItemDto() {}
        public TransferItemDto(TransferItem ti) {
            this.quantity = ti.getQuantity();
            if (ti.getMedicine() != null) {
                this.medicineId = ti.getMedicine().getId();
                this.medicineName = ti.getMedicine().getName();
            }
        }
        public Long getMedicineId() { return medicineId; }
        public void setMedicineId(Long id) { this.medicineId = id; }
        public String getMedicineName() { return medicineName; }
        public void setMedicineName(String n) { this.medicineName = n; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer q) { this.quantity = q; }
    }
}

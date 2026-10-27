package com.medilink.dto;

import com.medilink.model.Reservation;
import java.time.LocalDateTime;
import java.util.List;

public class ReservationResponse {
    private Long id;
    private String status;
    private String qrCodeToken;
    private LocalDateTime pickupSlot;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private PharmacyResponse pharmacy;
    private UserResponse patient;
    private List<ReservationItemResponse> items;

    public ReservationResponse() {}

    public ReservationResponse(Reservation res, List<ReservationItemResponse> items) {
        this.id = res.getId();
        this.status = res.getStatus();
        this.qrCodeToken = res.getQrCodeToken();
        this.pickupSlot = res.getPickupSlot();
        this.expiresAt = res.getExpiresAt();
        this.createdAt = res.getCreatedAt();
        this.items = items;
        if (res.getPharmacy() != null) {
            this.pharmacy = new PharmacyResponse(res.getPharmacy());
        }
        if (res.getPatient() != null) {
            this.patient = new UserResponse(res.getPatient());
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getQrCodeToken() { return qrCodeToken; }
    public void setQrCodeToken(String qrCodeToken) { this.qrCodeToken = qrCodeToken; }

    public LocalDateTime getPickupSlot() { return pickupSlot; }
    public void setPickupSlot(LocalDateTime pickupSlot) { this.pickupSlot = pickupSlot; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public PharmacyResponse getPharmacy() { return pharmacy; }
    public void setPharmacy(PharmacyResponse pharmacy) { this.pharmacy = pharmacy; }

    public UserResponse getPatient() { return patient; }
    public void setPatient(UserResponse patient) { this.patient = patient; }

    public List<ReservationItemResponse> getItems() { return items; }
    public void setItems(List<ReservationItemResponse> items) { this.items = items; }
}

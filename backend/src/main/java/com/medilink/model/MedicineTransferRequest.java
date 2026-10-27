package com.medilink.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "medicine_transfer_requests")
public class MedicineTransferRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requesting_pharmacy_id", nullable = false)
    private Pharmacy requestingPharmacy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fulfillment_pharmacy_id")
    private Pharmacy fulfillmentPharmacy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private User patient;

    @Column(nullable = false, length = 30)
    private String status = "PENDING"; // PENDING, ACCEPTED, FULFILLED, REJECTED, EXPIRED

    @Column(name = "pickup_otp", length = 10)
    private String pickupOtp;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public MedicineTransferRequest() {}

    public MedicineTransferRequest(Pharmacy requestingPharmacy, Pharmacy fulfillmentPharmacy, User patient) {
        this.requestingPharmacy = requestingPharmacy;
        this.fulfillmentPharmacy = fulfillmentPharmacy;
        this.patient = patient;
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.expiresAt = LocalDateTime.now().plusHours(24);
    }

    @PreUpdate
    protected void onUpdate() { this.updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Pharmacy getRequestingPharmacy() { return requestingPharmacy; }
    public void setRequestingPharmacy(Pharmacy r) { this.requestingPharmacy = r; }

    public Pharmacy getFulfillmentPharmacy() { return fulfillmentPharmacy; }
    public void setFulfillmentPharmacy(Pharmacy f) { this.fulfillmentPharmacy = f; }

    public User getPatient() { return patient; }
    public void setPatient(User p) { this.patient = p; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPickupOtp() { return pickupOtp; }
    public void setPickupOtp(String otp) { this.pickupOtp = otp; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime e) { this.expiresAt = e; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime c) { this.createdAt = c; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime u) { this.updatedAt = u; }
}

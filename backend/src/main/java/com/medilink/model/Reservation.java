package com.medilink.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pharmacy_id", nullable = false)
    private Pharmacy pharmacy;

    @Column(nullable = false, length = 30)
    private String status = "PENDING"; // PENDING, COMPLETED, EXPIRED, CANCELLED

    @Column(name = "qr_code_token", nullable = false, unique = true)
    private String qrCodeToken;

    @Column(name = "pickup_slot", nullable = false)
    private LocalDateTime pickupSlot;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Reservation() {}

    public Reservation(User patient, Pharmacy pharmacy, String qrCodeToken, LocalDateTime pickupSlot, LocalDateTime expiresAt) {
        this.patient = patient;
        this.pharmacy = pharmacy;
        this.qrCodeToken = qrCodeToken;
        this.pickupSlot = pickupSlot;
        this.expiresAt = expiresAt;
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getPatient() { return patient; }
    public void setPatient(User patient) { this.patient = patient; }

    public Pharmacy getPharmacy() { return pharmacy; }
    public void setPharmacy(Pharmacy pharmacy) { this.pharmacy = pharmacy; }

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
}

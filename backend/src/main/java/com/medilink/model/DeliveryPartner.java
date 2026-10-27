package com.medilink.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "delivery_partners")
public class DeliveryPartner {
    @Id
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "id")
    private User user;

    @Column(name = "vehicle_number", nullable = false, length = 50)
    private String vehicleNumber;

    @Column(name = "license_number", nullable = false, unique = true, length = 50)
    private String licenseNumber;

    @Column(nullable = false, length = 20)
    private String status = "AVAILABLE"; // AVAILABLE, BUSY, OFFLINE

    @Column(precision = 3, scale = 2)
    private BigDecimal rating = BigDecimal.valueOf(5.00);

    public DeliveryPartner() {}

    public DeliveryPartner(User user, String vehicleNumber, String licenseNumber) {
        this.user = user;
        this.vehicleNumber = vehicleNumber;
        this.licenseNumber = licenseNumber;
        this.status = "AVAILABLE";
        this.rating = BigDecimal.valueOf(5.00);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getRating() { return rating; }
    public void setRating(BigDecimal rating) { this.rating = rating; }
}

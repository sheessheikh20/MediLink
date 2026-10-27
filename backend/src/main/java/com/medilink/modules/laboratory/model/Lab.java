package com.medilink.modules.laboratory.model;

import com.medilink.model.User;
import jakarta.persistence.*;

@Entity
@Table(name = "labs")
public class Lab {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String address;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(name = "contact_number", length = 30)
    private String contactNumber;

    @Column(name = "is_verified", nullable = false)
    private Boolean isVerified = false;

    @Column(name = "home_collection_available", nullable = false)
    private Boolean homeCollectionAvailable = false;

    @Column(name = "operating_hours", length = 100)
    private String operatingHours;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    public Lab() {}

    public Lab(String name, String address, Double latitude, Double longitude, String contactNumber, Boolean homeCollectionAvailable, String operatingHours, User owner) {
        this.name = name;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.contactNumber = contactNumber;
        this.homeCollectionAvailable = homeCollectionAvailable != null ? homeCollectionAvailable : false;
        this.operatingHours = operatingHours;
        this.owner = owner;
        this.isVerified = false;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public Boolean getIsVerified() { return isVerified; }
    public void setIsVerified(Boolean isVerified) { this.isVerified = isVerified; }

    public Boolean getHomeCollectionAvailable() { return homeCollectionAvailable; }
    public void setHomeCollectionAvailable(Boolean homeCollectionAvailable) { this.homeCollectionAvailable = homeCollectionAvailable; }

    public String getOperatingHours() { return operatingHours; }
    public void setOperatingHours(String operatingHours) { this.operatingHours = operatingHours; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
}

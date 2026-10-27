package com.medilink.dto;

import com.medilink.model.Pharmacy;
import java.math.BigDecimal;
import java.time.LocalTime;

public class PharmacyResponse {
    private Long id;
    private String name;
    private String licenseNumber;
    private String address;
    private Double latitude;
    private Double longitude;
    private String phoneNumber;
    private BigDecimal rating;
    private Boolean isVerified;
    private LocalTime openTime;
    private LocalTime closeTime;
    private UserResponse owner;

    public PharmacyResponse() {}

    public PharmacyResponse(Pharmacy pharmacy) {
        this.id = pharmacy.getId();
        this.name = pharmacy.getName();
        this.licenseNumber = pharmacy.getLicenseNumber();
        this.address = pharmacy.getAddress();
        this.latitude = pharmacy.getLatitude();
        this.longitude = pharmacy.getLongitude();
        this.phoneNumber = pharmacy.getPhoneNumber();
        this.rating = pharmacy.getRating();
        this.isVerified = pharmacy.getIsVerified();
        this.openTime = pharmacy.getOpenTime();
        this.closeTime = pharmacy.getCloseTime();
        if (pharmacy.getOwner() != null) {
            this.owner = new UserResponse(pharmacy.getOwner());
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public BigDecimal getRating() { return rating; }
    public void setRating(BigDecimal rating) { this.rating = rating; }

    public Boolean getIsVerified() { return isVerified; }
    public void setIsVerified(Boolean verified) { isVerified = verified; }

    public LocalTime getOpenTime() { return openTime; }
    public void setOpenTime(LocalTime openTime) { this.openTime = openTime; }

    public LocalTime getCloseTime() { return closeTime; }
    public void setCloseTime(LocalTime closeTime) { this.closeTime = closeTime; }

    public UserResponse getOwner() { return owner; }
    public void setOwner(UserResponse owner) { this.owner = owner; }
}

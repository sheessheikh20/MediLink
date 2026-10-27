package com.medilink.modules.laboratory.dto;

import com.medilink.modules.laboratory.model.Lab;

public class LabResponse {
    private Long id;
    private String name;
    private String address;
    private Double latitude;
    private Double longitude;
    private String contactNumber;
    private Boolean isVerified;
    private Boolean homeCollectionAvailable;
    private String operatingHours;

    public LabResponse() {}

    public LabResponse(Lab lab) {
        this.id = lab.getId();
        this.name = lab.getName();
        this.address = lab.getAddress();
        this.latitude = lab.getLatitude();
        this.longitude = lab.getLongitude();
        this.contactNumber = lab.getContactNumber();
        this.isVerified = lab.getIsVerified();
        this.homeCollectionAvailable = lab.getHomeCollectionAvailable();
        this.operatingHours = lab.getOperatingHours();
    }

    // Getters and Setters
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
    public void setContactNumber(String c) { this.contactNumber = c; }

    public Boolean getIsVerified() { return isVerified; }
    public void setIsVerified(Boolean v) { this.isVerified = v; }

    public Boolean getHomeCollectionAvailable() { return homeCollectionAvailable; }
    public void setHomeCollectionAvailable(Boolean h) { this.homeCollectionAvailable = h; }

    public String getOperatingHours() { return operatingHours; }
    public void setOperatingHours(String o) { this.operatingHours = o; }
}

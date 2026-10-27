package com.medilink.dto;

import com.medilink.model.Supplier;

public class SupplierResponse {
    private Long id;
    private String name;
    private String contactEmail;
    private String contactPhone;
    private String address;
    private Long ownerId;

    public SupplierResponse() {}

    public SupplierResponse(Supplier s) {
        this.id = s.getId();
        this.name = s.getName();
        this.contactEmail = s.getContactEmail();
        this.contactPhone = s.getContactPhone();
        this.address = s.getAddress();
        if (s.getOwner() != null) {
            this.ownerId = s.getOwner().getId();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
}

package com.medilink.dto;

import com.medilink.model.Inventory;
import com.medilink.model.Pharmacy;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class DiscoveryResponse {
    private Long pharmacyId;
    private String pharmacyName;
    private String address;
    private Double latitude;
    private Double longitude;
    private BigDecimal rating;
    private String openTime;
    private String closeTime;
    private Boolean isOpen;
    private Double distance;

    private MedicineResponse medicine;
    private BigDecimal sellingPrice;
    private BigDecimal discountPercentage;
    private BigDecimal finalPrice;
    private Integer availableQuantity;
    private String estimatedPickupTime;

    public DiscoveryResponse() {}

    public DiscoveryResponse(Inventory inventory, double calculatedDistance) {
        Pharmacy p = inventory.getPharmacy();
        this.pharmacyId = p.getId();
        this.pharmacyName = p.getName();
        this.address = p.getAddress();
        this.latitude = p.getLatitude();
        this.longitude = p.getLongitude();
        this.rating = p.getRating();
        this.openTime = p.getOpenTime() != null ? p.getOpenTime().toString() : "";
        this.closeTime = p.getCloseTime() != null ? p.getCloseTime().toString() : "";
        this.isOpen = p.getIsVerified(); // default verified stores open for demo
        this.distance = BigDecimal.valueOf(calculatedDistance).setScale(2, RoundingMode.HALF_UP).doubleValue();

        if (inventory.getMedicine() != null) {
            this.medicine = new MedicineResponse(inventory.getMedicine());
        }
        
        this.sellingPrice = inventory.getSellingPrice();
        this.discountPercentage = inventory.getDiscountPercentage();
        
        // Calculate discounted final price
        BigDecimal discountFactor = BigDecimal.ONE.subtract(
                inventory.getDiscountPercentage().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
        );
        this.finalPrice = inventory.getSellingPrice().multiply(discountFactor).setScale(2, RoundingMode.HALF_UP);
        this.availableQuantity = inventory.getQuantity();
        this.estimatedPickupTime = "Within 30 minutes";
    }

    public Long getPharmacyId() { return pharmacyId; }
    public void setPharmacyId(Long pharmacyId) { this.pharmacyId = pharmacyId; }

    public String getPharmacyName() { return pharmacyName; }
    public void setPharmacyName(String pharmacyName) { this.pharmacyName = pharmacyName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public BigDecimal getRating() { return rating; }
    public void setRating(BigDecimal rating) { this.rating = rating; }

    public String getOpenTime() { return openTime; }
    public void setOpenTime(String openTime) { this.openTime = openTime; }

    public String getCloseTime() { return closeTime; }
    public void setCloseTime(String closeTime) { this.closeTime = closeTime; }

    public Boolean getIsOpen() { return isOpen; }
    public void setIsOpen(Boolean open) { isOpen = open; }

    public Double getDistance() { return distance; }
    public void setDistance(Double distance) { this.distance = distance; }

    public MedicineResponse getMedicine() { return medicine; }
    public void setMedicine(MedicineResponse medicine) { this.medicine = medicine; }

    public BigDecimal getSellingPrice() { return sellingPrice; }
    public void setSellingPrice(BigDecimal sellingPrice) { this.sellingPrice = sellingPrice; }

    public BigDecimal getDiscountPercentage() { return discountPercentage; }
    public void setDiscountPercentage(BigDecimal discountPercentage) { this.discountPercentage = discountPercentage; }

    public BigDecimal getFinalPrice() { return finalPrice; }
    public void setFinalPrice(BigDecimal finalPrice) { this.finalPrice = finalPrice; }

    public Integer getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(Integer availableQuantity) { this.availableQuantity = availableQuantity; }

    public String getEstimatedPickupTime() { return estimatedPickupTime; }
    public void setEstimatedPickupTime(String estimatedPickupTime) { this.estimatedPickupTime = estimatedPickupTime; }
}

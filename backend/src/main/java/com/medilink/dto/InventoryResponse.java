package com.medilink.dto;

import com.medilink.model.Inventory;
import java.math.BigDecimal;
import java.time.LocalDate;

public class InventoryResponse {
    private Long id;
    private Long pharmacyId;
    private MedicineResponse medicine;
    private Integer quantity;
    private String batchNumber;
    private LocalDate expiryDate;
    private BigDecimal purchasePrice;
    private BigDecimal sellingPrice;
    private BigDecimal discountPercentage;
    private Integer lowStockThreshold;

    public InventoryResponse() {}

    public InventoryResponse(Inventory inventory) {
        this.id = inventory.getId();
        this.pharmacyId = inventory.getPharmacy().getId();
        this.quantity = inventory.getQuantity();
        this.batchNumber = inventory.getBatchNumber();
        this.expiryDate = inventory.getExpiryDate();
        this.purchasePrice = inventory.getPurchasePrice();
        this.sellingPrice = inventory.getSellingPrice();
        this.discountPercentage = inventory.getDiscountPercentage();
        this.lowStockThreshold = inventory.getLowStockThreshold();
        if (inventory.getMedicine() != null) {
            this.medicine = new MedicineResponse(inventory.getMedicine());
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPharmacyId() { return pharmacyId; }
    public void setPharmacyId(Long pharmacyId) { this.pharmacyId = pharmacyId; }

    public MedicineResponse getMedicine() { return medicine; }
    public void setMedicine(MedicineResponse medicine) { this.medicine = medicine; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public BigDecimal getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(BigDecimal purchasePrice) { this.purchasePrice = purchasePrice; }

    public BigDecimal getSellingPrice() { return sellingPrice; }
    public void setSellingPrice(BigDecimal sellingPrice) { this.sellingPrice = sellingPrice; }

    public BigDecimal getDiscountPercentage() { return discountPercentage; }
    public void setDiscountPercentage(BigDecimal discountPercentage) { this.discountPercentage = discountPercentage; }

    public Integer getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(Integer lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }
}

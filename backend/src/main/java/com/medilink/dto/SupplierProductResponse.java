package com.medilink.dto;

import com.medilink.model.SupplierProduct;
import java.math.BigDecimal;

public class SupplierProductResponse {
    private Long id;
    private Long supplierId;
    private String supplierName;
    private Long medicineId;
    private String medicineName;
    private String genericName;
    private BigDecimal price;
    private Integer availableStock;
    private Integer deliveryDays;

    public SupplierProductResponse() {}

    public SupplierProductResponse(SupplierProduct sp) {
        this.id = sp.getId();
        this.price = sp.getPrice();
        this.availableStock = sp.getAvailableStock();
        this.deliveryDays = sp.getDeliveryDays();
        if (sp.getSupplier() != null) {
            this.supplierId = sp.getSupplier().getId();
            this.supplierName = sp.getSupplier().getName();
        }
        if (sp.getMedicine() != null) {
            this.medicineId = sp.getMedicine().getId();
            this.medicineName = sp.getMedicine().getName();
            this.genericName = sp.getMedicine().getGenericName();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public Long getMedicineId() { return medicineId; }
    public void setMedicineId(Long medicineId) { this.medicineId = medicineId; }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public String getGenericName() { return genericName; }
    public void setGenericName(String genericName) { this.genericName = genericName; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getAvailableStock() { return availableStock; }
    public void setAvailableStock(Integer availableStock) { this.availableStock = availableStock; }

    public Integer getDeliveryDays() { return deliveryDays; }
    public void setDeliveryDays(Integer deliveryDays) { this.deliveryDays = deliveryDays; }
}

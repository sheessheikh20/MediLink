package com.medilink.dto;

import com.medilink.model.PurchaseOrder;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PurchaseOrderResponse {
    private Long id;
    private Long pharmacyId;
    private String pharmacyName;
    private Long supplierId;
    private String supplierName;
    private String status;
    private BigDecimal totalPrice;
    private LocalDateTime createdAt;
    private List<PurchaseOrderItemResponse> items;

    public PurchaseOrderResponse() {}

    public PurchaseOrderResponse(PurchaseOrder po, List<PurchaseOrderItemResponse> items) {
        this.id = po.getId();
        this.status = po.getStatus();
        this.totalPrice = po.getTotalPrice();
        this.createdAt = po.getCreatedAt();
        this.items = items;
        if (po.getPharmacy() != null) {
            this.pharmacyId = po.getPharmacy().getId();
            this.pharmacyName = po.getPharmacy().getName();
        }
        if (po.getSupplier() != null) {
            this.supplierId = po.getSupplier().getId();
            this.supplierName = po.getSupplier().getName();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPharmacyId() { return pharmacyId; }
    public void setPharmacyId(Long pharmacyId) { this.pharmacyId = pharmacyId; }

    public String getPharmacyName() { return pharmacyName; }
    public void setPharmacyName(String pharmacyName) { this.pharmacyName = pharmacyName; }

    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<PurchaseOrderItemResponse> getItems() { return items; }
    public void setItems(List<PurchaseOrderItemResponse> items) { this.items = items; }
}

package com.medilink.dto;

import com.medilink.model.PurchaseOrderItem;
import java.math.BigDecimal;

public class PurchaseOrderItemResponse {
    private Long id;
    private Long medicineId;
    private String medicineName;
    private Integer quantity;
    private BigDecimal priceAtOrder;

    public PurchaseOrderItemResponse() {}

    public PurchaseOrderItemResponse(PurchaseOrderItem item) {
        this.id = item.getId();
        this.quantity = item.getQuantity();
        this.priceAtOrder = item.getPriceAtOrder();
        if (item.getMedicine() != null) {
            this.medicineId = item.getMedicine().getId();
            this.medicineName = item.getMedicine().getName();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getMedicineId() { return medicineId; }
    public void setMedicineId(Long medicineId) { this.medicineId = medicineId; }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getPriceAtOrder() { return priceAtOrder; }
    public void setPriceAtOrder(BigDecimal priceAtOrder) { this.priceAtOrder = priceAtOrder; }
}

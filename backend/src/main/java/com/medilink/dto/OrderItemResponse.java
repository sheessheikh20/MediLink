package com.medilink.dto;

import com.medilink.model.OrderItem;
import java.math.BigDecimal;

public class OrderItemResponse {
    private Long id;
    private Long medicineId;
    private String medicineName;
    private String genericName;
    private Integer quantity;
    private BigDecimal priceAtPurchase;

    public OrderItemResponse() {}

    public OrderItemResponse(OrderItem item) {
        this.id = item.getId();
        this.quantity = item.getQuantity();
        this.priceAtPurchase = item.getPriceAtPurchase();
        if (item.getMedicine() != null) {
            this.medicineId = item.getMedicine().getId();
            this.medicineName = item.getMedicine().getName();
            this.genericName = item.getMedicine().getGenericName();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getMedicineId() { return medicineId; }
    public void setMedicineId(Long medicineId) { this.medicineId = medicineId; }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public String getGenericName() { return genericName; }
    public void setGenericName(String genericName) { this.genericName = genericName; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getPriceAtPurchase() { return priceAtPurchase; }
    public void setPriceAtPurchase(BigDecimal priceAtPurchase) { this.priceAtPurchase = priceAtPurchase; }
}

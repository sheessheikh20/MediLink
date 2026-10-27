package com.medilink.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class SupplierProductRequest {
    @NotNull(message = "Medicine ID is required")
    private Long medicineId;

    @NotNull(message = "Wholesale price is required")
    private BigDecimal price;

    @NotNull(message = "Available wholesale stock is required")
    private Integer availableStock;

    private Integer deliveryDays = 3;

    public SupplierProductRequest() {}

    public Long getMedicineId() { return medicineId; }
    public void setMedicineId(Long medicineId) { this.medicineId = medicineId; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getAvailableStock() { return availableStock; }
    public void setAvailableStock(Integer availableStock) { this.availableStock = availableStock; }

    public Integer getDeliveryDays() { return deliveryDays; }
    public void setDeliveryDays(Integer deliveryDays) { this.deliveryDays = deliveryDays; }
}

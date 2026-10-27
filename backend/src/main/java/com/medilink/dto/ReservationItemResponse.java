package com.medilink.dto;

import com.medilink.model.ReservationItem;
import java.math.BigDecimal;

public class ReservationItemResponse {
    private Long id;
    private Long medicineId;
    private String medicineName;
    private String genericName;
    private Integer quantity;
    private BigDecimal priceAtReservation;

    public ReservationItemResponse() {}

    public ReservationItemResponse(ReservationItem item) {
        this.id = item.getId();
        this.quantity = item.getQuantity();
        this.priceAtReservation = item.getPriceAtReservation();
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

    public BigDecimal getPriceAtReservation() { return priceAtReservation; }
    public void setPriceAtReservation(BigDecimal priceAtReservation) { this.priceAtReservation = priceAtReservation; }
}

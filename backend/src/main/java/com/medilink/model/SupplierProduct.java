package com.medilink.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "supplier_products", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"supplier_id", "medicine_id"})
})
public class SupplierProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "available_stock", nullable = false)
    private Integer availableStock = 0;

    @Column(name = "delivery_days")
    private Integer deliveryDays = 3;

    public SupplierProduct() {}

    public SupplierProduct(Supplier supplier, Medicine medicine, BigDecimal price, Integer availableStock, Integer deliveryDays) {
        this.supplier = supplier;
        this.medicine = medicine;
        this.price = price;
        this.availableStock = availableStock != null ? availableStock : 0;
        this.deliveryDays = deliveryDays != null ? deliveryDays : 3;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Supplier getSupplier() { return supplier; }
    public void setSupplier(Supplier supplier) { this.supplier = supplier; }

    public Medicine getMedicine() { return medicine; }
    public void setMedicine(Medicine medicine) { this.medicine = medicine; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getAvailableStock() { return availableStock; }
    public void setAvailableStock(Integer availableStock) { this.availableStock = availableStock; }

    public Integer getDeliveryDays() { return deliveryDays; }
    public void setDeliveryDays(Integer deliveryDays) { this.deliveryDays = deliveryDays; }
}

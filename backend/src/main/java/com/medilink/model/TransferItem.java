package com.medilink.model;

import jakarta.persistence.*;

@Entity
@Table(name = "transfer_items")
public class TransferItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transfer_request_id", nullable = false)
    private MedicineTransferRequest transferRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    @Column(nullable = false)
    private Integer quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reserved_inventory_id")
    private Inventory reservedInventory;

    public TransferItem() {}

    public TransferItem(MedicineTransferRequest request, Medicine medicine, Integer quantity, Inventory reserved) {
        this.transferRequest = request;
        this.medicine = medicine;
        this.quantity = quantity;
        this.reservedInventory = reserved;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public MedicineTransferRequest getTransferRequest() { return transferRequest; }
    public void setTransferRequest(MedicineTransferRequest r) { this.transferRequest = r; }

    public Medicine getMedicine() { return medicine; }
    public void setMedicine(Medicine m) { this.medicine = m; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer q) { this.quantity = q; }

    public Inventory getReservedInventory() { return reservedInventory; }
    public void setReservedInventory(Inventory i) { this.reservedInventory = i; }
}

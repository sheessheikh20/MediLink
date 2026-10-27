package com.medilink.core.events;

import java.math.BigDecimal;

public class OrderPlacedEvent extends DomainEvent {

    private final Long orderId;
    private final Long patientId;
    private final Long pharmacyId;
    private final BigDecimal totalAmount;
    private final String paymentMethod;
    private final String paymentStatus;

    public OrderPlacedEvent(Long actorId, Long orderId, Long patientId, Long pharmacyId, BigDecimal totalAmount, String paymentMethod, String paymentStatus) {
        super(actorId);
        this.orderId = orderId;
        this.patientId = patientId;
        this.pharmacyId = pharmacyId;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
    }

    public Long getOrderId() {
        return orderId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public Long getPharmacyId() {
        return pharmacyId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }
}

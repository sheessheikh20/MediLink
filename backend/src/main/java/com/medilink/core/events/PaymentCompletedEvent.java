package com.medilink.core.events;

import java.math.BigDecimal;

public class PaymentCompletedEvent extends DomainEvent {

    private final Long orderId;
    private final Long userId;
    private final BigDecimal amount;
    private final String description;

    public PaymentCompletedEvent(Long actorId, Long orderId, Long userId, BigDecimal amount, String description) {
        super(actorId);
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.description = description;
    }

    public Long getOrderId() {
        return orderId;
    }

    public Long getUserId() {
        return userId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }
}

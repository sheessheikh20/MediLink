package com.medilink.core.events;

import java.time.Instant;
import java.util.UUID;

public abstract class DomainEvent {

    private final UUID eventId;
    private final Instant occurredAt;
    private final Long actorId;
    private final String eventType;

    protected DomainEvent(Long actorId) {
        this.eventId = UUID.randomUUID();
        this.occurredAt = Instant.now();
        this.actorId = actorId;
        this.eventType = this.getClass().getSimpleName();
    }

    public UUID getEventId() {
        return eventId;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public Long getActorId() {
        return actorId;
    }

    public String getEventType() {
        return eventType;
    }
}

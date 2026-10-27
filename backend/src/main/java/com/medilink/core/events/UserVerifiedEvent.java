package com.medilink.core.events;

public class UserVerifiedEvent extends DomainEvent {

    private final Long userId;
    private final String email;

    public UserVerifiedEvent(Long actorId, Long userId, String email) {
        super(actorId);
        this.userId = userId;
        this.email = email;
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }
}

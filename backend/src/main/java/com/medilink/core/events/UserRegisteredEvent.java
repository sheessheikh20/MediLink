package com.medilink.core.events;

import com.medilink.model.Role;

public class UserRegisteredEvent extends DomainEvent {

    private final Long userId;
    private final String name;
    private final String email;
    private final Role role;

    public UserRegisteredEvent(Long actorId, Long userId, String name, String email, Role role) {
        super(actorId);
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public Long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }
}

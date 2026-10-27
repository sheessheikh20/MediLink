package com.medilink.core.events;

public class LoginSuccessEvent extends DomainEvent {

    private final String email;
    private final String ipAddress;
    private final String userAgent;

    public LoginSuccessEvent(Long actorId, String email, String ipAddress, String userAgent) {
        super(actorId);
        this.email = email;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
    }

    public String getEmail() {
        return email;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }
}

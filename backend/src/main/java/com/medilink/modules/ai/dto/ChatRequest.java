package com.medilink.modules.ai.dto;

public class ChatRequest {
    private String message;
    private String mode; // "MEDICINE" or "GENERAL"

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }
}

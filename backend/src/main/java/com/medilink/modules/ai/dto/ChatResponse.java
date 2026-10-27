package com.medilink.modules.ai.dto;

public class ChatResponse {
    private String reply;
    private String mode;
    private boolean simulated;

    public ChatResponse(String reply, String mode, boolean simulated) {
        this.reply = reply;
        this.mode = mode;
        this.simulated = simulated;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public boolean isSimulated() {
        return simulated;
    }

    public void setSimulated(boolean simulated) {
        this.simulated = simulated;
    }
}

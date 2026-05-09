package com.example.demo;

public class AgentDecision {

    private boolean success;
    private Long slotId;
    private String message;

    public AgentDecision() {
    }

    public AgentDecision(boolean success, Long slotId, String message) {
        this.success = success;
        this.slotId = slotId;
        this.message = message;
    }

    public boolean isSuccess() { return success; }
    public Long getSlotId() { return slotId; }
    public String getMessage() { return message; }

    public void setSuccess(boolean success) { this.success = success; }
    public void setSlotId(Long slotId) { this.slotId = slotId; }
    public void setMessage(String message) { this.message = message; }

    public static AgentDecision success(Long slotId, String message) {
        return new AgentDecision(true, slotId, message);
    }

    public static AgentDecision failure(String message) {
        return new AgentDecision(false, null, message);
    }
}

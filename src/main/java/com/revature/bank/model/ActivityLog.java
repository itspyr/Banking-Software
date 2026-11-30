package com.revature.bank.model;

import java.time.LocalDateTime;

public class ActivityLog {
    private String logId;
    private int employeeId;
    private String actionType;   // e.g. WIRE_TRANSFER, FREEZE_ACCOUNT, CREATE_NOTE, VIEW_CUSTOMER
    private String targetType;   // "ACCOUNT" or "CUSTOMER"
    private int targetId;
    private String details;
    private LocalDateTime createdAt;

    public ActivityLog(String logId, int employeeId, String actionType, String targetType,
                       int targetId, String details, LocalDateTime createdAt) {
        this.logId = logId;
        this.employeeId = employeeId;
        this.actionType = actionType;
        this.targetType = targetType;
        this.targetId = targetId;
        this.details = details;
        this.createdAt = createdAt;
    }

    public ActivityLog(int employeeId, String actionType, String targetType, int targetId, String details) {
        this(null, employeeId, actionType, targetType, targetId, details, LocalDateTime.now());
    }

    public String getLogId() { return logId; }
    public void setLogId(String logId) { this.logId = logId; }
    public int getEmployeeId() { return employeeId; }
    public String getActionType() { return actionType; }
    public String getTargetType() { return targetType; }
    public int getTargetId() { return targetId; }
    public String getDetails() { return details; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return "[" + createdAt + "] Employee #" + employeeId + " | " + actionType
                + " | " + targetType + " #" + targetId + " | " + details;
    }
}
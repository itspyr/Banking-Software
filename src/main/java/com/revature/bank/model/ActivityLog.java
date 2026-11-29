package com.revature.bank.model;

import java.time.LocalDateTime;

public class ActivityLog {
    private String logId;
    private int employeeId;
    private String actionType;
    private int targetId;
    private String details;
    private LocalDateTime createdAt;


    public ActivityLog(String logId, int employeeId, String actionType, int targetId, String details, LocalDateTime createdAt) {
        this.logId = logId;
        this.employeeId = employeeId;
        this.actionType = actionType;
        this.targetId = targetId;
        this.details = details;
        this.createdAt = createdAt;
    }

    public ActivityLog(int employeeId, String actionType, int targetId, String details) {
        this.employeeId = employeeId;
        this.actionType = actionType;
        this.targetId = targetId;
        this.details = details;
        this.createdAt = LocalDateTime.now();
    }

    public String getLogId() {
        return logId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getActionType() {
        return actionType;
    }

    public int getTargetId() {
        return targetId;
    }

    public String getDetails() {
        return details;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setLogId(String logId) {
        this.logId = logId;
    }

    @Override
    public String toString() {
        return "[" + createdAt + "] Employee #" + employeeId + " | " + actionType + " | Target #" + targetId + " | " + details;
    }
}

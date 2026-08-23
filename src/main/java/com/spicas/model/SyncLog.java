package com.spicas.model;

import java.time.LocalDateTime;

public class SyncLog {
    private int id;
    private String platform;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String status;
    private int studentsProcessed;
    private int successCount;
    private int failCount;
    private String message;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getStudentsProcessed() { return studentsProcessed; }
    public void setStudentsProcessed(int studentsProcessed) { this.studentsProcessed = studentsProcessed; }
    public int getSuccessCount() { return successCount; }
    public void setSuccessCount(int successCount) { this.successCount = successCount; }
    public int getFailCount() { return failCount; }
    public void setFailCount(int failCount) { this.failCount = failCount; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}

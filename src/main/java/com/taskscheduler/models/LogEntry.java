package com.taskscheduler.models;

import java.util.Date;
import java.util.UUID;

public class LogEntry {
    private String logId;
    private String message;
    private Date timestamp;

    public LogEntry(String message) {
        this.logId = UUID.randomUUID().toString();
        this.message = message;
        this.timestamp = new Date();
    }

    public String getLogId() { return logId; }
    public String getMessage() { return message; }
    public Date getTimestamp() { return timestamp; }
}

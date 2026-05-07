package com.taskscheduler.models;

import java.util.UUID;

public class Task {
    private String taskId;
    private String title;
    private int priority; // Lower number means higher priority (e.g., 1 is top priority)
    private String deadline; // YYYY-MM-DD
    private String status; // Pending, In Progress, Completed
    
    public Task() {
        this.taskId = "T-" + UUID.randomUUID().toString().substring(0, 6);
    }

    public Task(String taskId, String title, int priority, String deadline, String status) {
        this.taskId = taskId;
        this.title = title;
        this.priority = priority;
        this.deadline = deadline;
        this.status = status;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Custom clone method to prevent reference issues in structures
    public Task cloneTask() {
        return new Task(this.taskId, this.title, this.priority, this.deadline, this.status);
    }
}

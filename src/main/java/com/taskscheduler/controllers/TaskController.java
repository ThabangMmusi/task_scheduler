package com.taskscheduler.controllers;

import com.taskscheduler.models.LogEntry;
import com.taskscheduler.models.Task;
import com.taskscheduler.services.TaskSchedulerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    @Autowired
    private TaskSchedulerService taskService;

    // Default endpoint returns pending tasks (BST)
    @GetMapping
    public List<Task> getTasksByPriority() {
        return taskService.getTasksByPriority();
    }
    
    @GetMapping("/queue")
    public List<LogEntry> getQueue() {
        return taskService.getNotificationQueue();
    }

    @PostMapping("/queue/pop")
    public LogEntry popNotification() {
        return taskService.deleteNotification();
    }

    @GetMapping("/stack")
    public List<Task> getStack() {
        return taskService.getTaskStack();
    }
    
    // New endpoint for action logs
    @GetMapping("/log")
    public List<LogEntry> getActionLog() {
        return taskService.getAllLogs();
    }

    @GetMapping("/search")
    public List<Task> getRecentSearches() {
        return taskService.getRecentSearches();
    }

    @GetMapping("/{id}")
    public Task searchTask(@PathVariable String id) {
        return taskService.searchTask(id);
    }

    @PostMapping
    public Task addTask(@RequestBody Task task) {
        return taskService.addTask(task, "USER");
    }

    @DeleteMapping("/{id}")
    public boolean deleteTask(@PathVariable String id) {
        return taskService.deleteTask(id, "USER");
    }

    @PostMapping("/{id}/status")
    public Task updateStatus(@PathVariable String id, @RequestParam String status) {
        return taskService.updateTaskStatus(id, status);
    }
    
    @PostMapping("/execute")
    public Task executeNextTask() {
        return taskService.executeNextTask("USER");
    }
    
    @PostMapping("/undo")
    public boolean undo() {
        return taskService.undo();
    }

    @PostMapping("/redo")
    public boolean redo() {
        return taskService.redo();
    }
}

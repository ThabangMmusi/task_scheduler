package com.taskscheduler.services;

import com.taskscheduler.datastructures.ActionStack;
import com.taskscheduler.datastructures.BST;
import com.taskscheduler.datastructures.DoublyLinkedList;
import com.taskscheduler.datastructures.NotificationQueue;
import com.taskscheduler.models.LogEntry;
import com.taskscheduler.models.Task;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class TaskSchedulerService {

    private final DoublyLinkedList actionLog;
    private final BST taskTree;
    private final ActionStack undoStack;
    private final ActionStack redoStack;
    private final NotificationQueue notificationQueue;
    private final com.taskscheduler.datastructures.TaskStack taskStack;
    
    // Innovatively using Arrays for a "Recent Searches" fixed-size cache
    private final Task[] recentSearches;
    private int cacheIndex = 0;

    public TaskSchedulerService() {
        this.actionLog = new DoublyLinkedList();
        this.taskTree = new BST();
        this.undoStack = new ActionStack();
        this.redoStack = new ActionStack();
        this.notificationQueue = new NotificationQueue();
        this.taskStack = new com.taskscheduler.datastructures.TaskStack();
        this.recentSearches = new Task[5]; // Fixed size array
    }

    public Task addTask(Task task, String source) {
        // Validation/Defaults
        if (task.getTaskId() == null || task.getTaskId().isEmpty()) {
            task.setTaskId(java.util.UUID.randomUUID().toString().substring(0, 8)); // Short random ID
        }
        if (task.getStatus() == null) task.setStatus("Pending");

        taskTree.insert(task);
        
        String prefix = "Added";
        if ("UNDO".equals(source)) prefix = "Undo Delete";
        else if ("REDO".equals(source)) prefix = "Redo Add";

        LogEntry log = new LogEntry(prefix + " Task: " + task.getTitle() + " [Priority: " + task.getPriority() + "]");
        actionLog.add(log);
        notificationQueue.insert(log);

        if ("USER".equals(source)) {
            undoStack.insert("ADD", task);
            // Clear redo stack on new action
            while (!redoStack.isEmpty()){
                redoStack.delete();    
            }
        }
        
        return task;
    }

    public boolean deleteTask(String taskId, String source) {
        Task taskToDelete = searchAllDataStructures(taskId);
        
        if (taskToDelete != null) {
            taskTree.delete(taskId);
            taskStack.remove(taskId);
            
            String prefix = "Deleted";
            if ("UNDO".equals(source)) prefix = "Undo Add";
            else if ("REDO".equals(source)) prefix = "Redo Delete";

            LogEntry log = new LogEntry(prefix + " Task: " + taskToDelete.getTitle());
            actionLog.add(log);
            notificationQueue.insert(log);

            if ("USER".equals(source)) {
                undoStack.insert("DELETE", taskToDelete);
                while (!redoStack.isEmpty()) redoStack.delete();
            }
            return true;
        }
        return false;
    }

    public Task executeNextTask(String source) {
        Task task = taskTree.popHighestPriorityTask();
        if (task != null) {
            task.setStatus("Completed");
            taskStack.insert(task);
            
            String prefix = "Executed";
            if ("UNDO".equals(source)) prefix = "Undo Execute";
            else if ("REDO".equals(source)) prefix = "Redo Execute";

            LogEntry log = new LogEntry(prefix + " Task: " + task.getTitle());
            actionLog.add(log);
            notificationQueue.insert(log);

            if ("USER".equals(source)) {
                undoStack.insert("EXECUTE", task);
                while (!redoStack.isEmpty()) redoStack.delete();
            }
            return task;
        }
        return null;
    }

    private Task searchAllDataStructures(String taskId) {
        Task found = taskTree.search(taskId);
        if (found != null) return found;
        
        // Check Stack
        for (Task t : taskStack.toList()) {
            if (t.getTaskId().equals(taskId)) return t;
        }
        return null;
    }

    public Task updateTaskStatus(String taskId, String newStatus) {
        Task task = searchAllDataStructures(taskId);
        if (task != null) {
            String oldStatus = task.getStatus();
            task.setStatus(newStatus);
            
            LogEntry log = new LogEntry("Status updated for Task: " + task.getTitle() + " (" + oldStatus + " -> " + newStatus + ")");
            actionLog.add(log);
            notificationQueue.insert(log);

            if (newStatus.equals("Completed") && !oldStatus.equals("Completed")) {
                taskTree.delete(taskId); // completely remove from BST
                taskStack.insert(task);
            } else if (!newStatus.equals("Completed") && oldStatus.equals("Completed")) {
                taskStack.remove(taskId);
                taskTree.insert(task); // add back to BST
            }
            return task;
        }
        return null;
    }

    public Task searchTask(String taskId) {
        // First check array cache
        for (Task cachedTask : recentSearches) {
            if (cachedTask != null && cachedTask.getTaskId().equals(taskId)) {
                return cachedTask;
            }
        }
        
        Task found = searchAllDataStructures(taskId);
        
        if (found != null) {
            // Add to array cache
            recentSearches[cacheIndex] = found;
            cacheIndex = (cacheIndex + 1) % recentSearches.length;
        }
        
        return found;
    }

    public boolean undo() {
        if (undoStack.isEmpty()) return false;
        
        ActionStack.Action action = undoStack.delete();
        if (action.type.equals("ADD")) {
            deleteTask(action.task.getTaskId(), "UNDO");
            redoStack.insert("ADD", action.task);
        } else if (action.type.equals("DELETE")) {
            addTask(action.task, "UNDO");
            redoStack.insert("DELETE", action.task);
        } else if (action.type.equals("EXECUTE")) {
            taskStack.remove(action.task.getTaskId()); // pop from completed
            action.task.setStatus("Pending");
            taskTree.insert(action.task); // Add back to BST
            redoStack.insert("EXECUTE", action.task);
            
            LogEntry log = new LogEntry("Undo Execute Task: " + action.task.getTitle());
            actionLog.add(log);
            notificationQueue.insert(log);
        }
        return true;
    }

    public boolean redo() {
        if (redoStack.isEmpty()) return false;
        
        ActionStack.Action action = redoStack.delete();
        if (action.type.equals("ADD")) {
            addTask(action.task, "REDO");
            undoStack.insert("ADD", action.task);
        } else if (action.type.equals("DELETE")) {
            deleteTask(action.task.getTaskId(), "REDO");
            undoStack.insert("DELETE", action.task);
        } else if (action.type.equals("EXECUTE")) {
            taskTree.delete(action.task.getTaskId());
            action.task.setStatus("Completed");
            taskStack.insert(action.task);
            undoStack.insert("EXECUTE", action.task);
            
            LogEntry log = new LogEntry("Redo Execute Task: " + action.task.getTitle());
            actionLog.add(log);
            notificationQueue.insert(log);
        }
        return true;
    }
    
    public List<LogEntry> getAllLogs() {
        return actionLog.toList();
    }

    public List<Task> getTasksByPriority() {
        return taskTree.getTasksInOrder();
    }
    
    public List<LogEntry> getNotificationQueue() {
        return notificationQueue.toList();
    }
    
    public LogEntry deleteNotification() {
        return notificationQueue.delete();
    }

    public List<Task> getTaskStack() {
        return taskStack.toList();
    }
    
    public List<Task> getRecentSearches() {
        return Arrays.asList(recentSearches);
    }
}

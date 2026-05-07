# Notification Queue Plan

## Goal
Repurpose the existing Queue data structure to exclusively handle System Notifications, removing its responsibility from Task Execution. Move the notification UI to the left side and prevent overlapping. 

## Proposed Changes
1. **BST.java**: Add a new method `popHighestPriorityTask()` to fetch and remove the highest priority task (lowest number) from the BST.
2. **NotificationQueue.java**: Rename `TaskQueue.java` to `NotificationQueue.java`, change the `Node` structure to hold `LogEntry`, and simplify `enqueue` to act as a standard FIFO queue.
3. **TaskSchedulerService.java**: Replace all `TaskQueue` references with `NotificationQueue`, fetch the task to execute using `taskTree.popHighestPriorityTask()`, and enqueue `LogEntry` messages to the new `NotificationQueue`.
4. **TaskController.java**: Update the `/api/tasks/queue` endpoint to return `List<LogEntry>`.
5. **style.css**: Change `.toast-container` `right: 20px;` to `left: 20px;`.
6. **app.js**: Update UI logic to use the backend `NotificationQueue`.

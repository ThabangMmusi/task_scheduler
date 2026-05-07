package com.taskscheduler;

import com.taskscheduler.datastructures.BST;
import com.taskscheduler.datastructures.DoublyLinkedList;
import com.taskscheduler.datastructures.NotificationQueue;
import com.taskscheduler.models.LogEntry;
import com.taskscheduler.models.Task;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TaskSchedulerApplicationTests {

    @Test
    void testDoublyLinkedList() {
        DoublyLinkedList list = new DoublyLinkedList();
        LogEntry log1 = new LogEntry("First action");
        LogEntry log2 = new LogEntry("Second action");
        
        list.add(log1);
        list.add(log2);
        
        java.util.List<LogEntry> allLogs = list.toList();
        assertEquals(2, allLogs.size());
        assertEquals(log1.getLogId(), allLogs.get(0).getLogId());
        
        list.delete(log1.getLogId());
        allLogs = list.toList();
        assertEquals(1, allLogs.size());
        assertEquals(log2.getLogId(), allLogs.get(0).getLogId());
    }

    @Test
    void testBinarySearchTree() {
        BST bst = new BST();
        Task t1 = new Task("T1", "Mid", 5, "2024-01-01", "Pending");
        Task t2 = new Task("T2", "High", 1, "2024-01-02", "Pending");
        Task t3 = new Task("T3", "Low", 10, "2024-01-03", "Pending");
        
        bst.insert(t1);
        bst.insert(t2);
        bst.insert(t3);
        
        // In-order traversal should return priority 1, 5, 10
        var sorted = bst.getTasksInOrder();
        assertEquals(3, sorted.size());
        assertEquals("T2", sorted.get(0).getTaskId());
        assertEquals("T1", sorted.get(1).getTaskId());
        assertEquals("T3", sorted.get(2).getTaskId());
        
        bst.delete("T1");
        assertEquals(2, bst.getTasksInOrder().size());
    }

    @Test
    void testNotificationQueue() {
        NotificationQueue queue = new NotificationQueue();
        LogEntry log1 = new LogEntry("First");
        LogEntry log2 = new LogEntry("Second");
        
        queue.insert(log1);
        queue.insert(log2); 
        
        java.util.List<LogEntry> list = queue.toList();
        assertEquals(2, list.size());
        assertEquals("First", list.get(0).getMessage());
        assertEquals("Second", list.get(1).getMessage());
    }
}

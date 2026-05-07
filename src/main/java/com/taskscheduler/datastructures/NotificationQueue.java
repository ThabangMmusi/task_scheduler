package com.taskscheduler.datastructures;

import com.taskscheduler.models.LogEntry;

import java.util.ArrayList;
import java.util.List;

public class NotificationQueue {
    public static class Node {
        public LogEntry log;
        public Node next;

        public Node(LogEntry log) {
            this.log = log;
        }
    }

    private Node first = null, pb = null, aux = null;

    // Standard FIFO Insert
    public void insert(LogEntry log) {
        aux = new Node(log);
        aux.next = null;
        
        if (isEmpty()) {
            first = aux;
        } else {
            pb.next = aux;
        }
        pb = aux;
    }

    public LogEntry delete() {
        if (isEmpty()) return null;
        LogEntry log = first.log;
        first = first.next;
        if (isEmpty()) pb = null;
        return log;
    }

    public boolean isEmpty() {
        return first == null;
    }

    public List<LogEntry> toList() {
        List<LogEntry> list = new ArrayList<>();
        Node current = first;
        while (current != null) {
            list.add(current.log);
            current = current.next;
        }
        return list;
    }
}

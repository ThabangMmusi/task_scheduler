package com.taskscheduler.datastructures;

import com.taskscheduler.models.LogEntry;
import java.util.ArrayList;
import java.util.List;

public class DoublyLinkedList {
    public static class Node {
        public LogEntry log;
        public Node next;
        public Node previous;

        public Node(LogEntry log) {
            this.log = log;
        }
    }

    private Node first = null;
    private Node last = null;

    // Append to the end of the list chronologically
    public void add(LogEntry log) {
        Node aux = new Node(log);
        if (isEmpty()) {
            first = last = aux;
        } else {
            last.next = aux;
            aux.previous = last;
            last = aux;
        }
    }

    // Delete a log by ID (if needed, though logs usually aren't deleted)
    public boolean delete(String logId) {
        Node current = first;
        while (current != null) {
            if (current.log.getLogId().equals(logId)) {
                if (current == first) {
                    first = current.next;
                    if (!isEmpty()) {
                        first.previous = null;
                    } else {
                        last = null;
                    }
                } else if (current == last) {
                    last = current.previous;
                    if (last != null) {
                        last.next = null;
                    } else {
                        first = null;
                    }
                } else {
                    current.previous.next = current.next;
                    current.next.previous = current.previous;
                }
                return true;
            }
            current = current.next;
        }
        return false;
    }
    
    // Get all logs
    public List<LogEntry> toList() {
        List<LogEntry> list = new ArrayList<>();
        Node current = first;
        while (current != null) {
            list.add(current.log);
            current = current.next;
        }
        return list;
    }

    public boolean isEmpty() {
        return first == null;
    }
}

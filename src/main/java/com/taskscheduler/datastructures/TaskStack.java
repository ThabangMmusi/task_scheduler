package com.taskscheduler.datastructures;

import com.taskscheduler.models.Task;

import java.util.ArrayList;
import java.util.List;

public class TaskStack {
    public static class Node {
        public Task task;
        public Node previous;
        
        public Node(Task task) {
            this.task = task.cloneTask();
        }
    }

    public Node last = null, pb = null, aux = null;

    // Standard LIFO Insert (push) for completed tasks
    public void insert(Task task) {
        Node newNode = new Node(task);
        newNode.previous = aux;
        aux = newNode;
        if (aux.previous == null) {
            last = aux;
        }
    }

    public Task delete() {
        if (isEmpty()) return null;
        Task task = aux.task;
        aux = aux.previous;
        return task;
    }
    
    public boolean remove(String taskId) {
        if (isEmpty()) return false;
        
        if (aux.task.getTaskId().equals(taskId)) {
            aux = aux.previous;
            if (isEmpty()) last = null;
            return true;
        }
        
        Node current = aux;
        while (current.previous != null) {
            if (current.previous.task.getTaskId().equals(taskId)) {
                current.previous = current.previous.previous;
                if (current.previous == null) {
                    last = current;
                }
                return true;
            }
            current = current.previous;
        }
        return false;
    }

    public boolean isEmpty() {
        return aux == null;
    }
    


    public List<Task> toList() {
        List<Task> list = new ArrayList<>();
        Node current = aux;
        while (current != null) {
            list.add(current.task);
            current = current.previous;
        }
        return list;
    }
}

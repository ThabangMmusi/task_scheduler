package com.taskscheduler.datastructures;

import com.taskscheduler.models.Task;
import java.util.ArrayList;
import java.util.List;

public class BST {
    public static class Node {
        public Task task;
        public Node left;
        public Node right;

        public Node(Task task) {
            this.task = task;
        }
    }

    private Node root;

    // Insert recursively based on Priority. If priorities are equal, compare by ID.
    public void insert(Task task) {
        root = insertRecursive(root, task);
    }

    private Node insertRecursive(Node currentRoot, Task task) {
        if (currentRoot == null) {
            return new Node(task);
        }

        if (task.getPriority() > currentRoot.task.getPriority()) {
            currentRoot.right = insertRecursive(currentRoot.right, task);
        } else {
            currentRoot.left = insertRecursive(currentRoot.left, task);
        }
        return currentRoot;
    }
    
    public Task popHighestPriorityTask() {
        if (root == null) return null;
        Task highest = findSmallestTask(root);
        delete(highest.getTaskId());
        return highest;
    }
    
    public boolean delete(String taskId) {
        // Since this BST is sorted by priority, finding by taskId requires searching the whole tree.
        // A better approach for deletion is to first find the task, get its priority, then delete.
        Task taskToDelete = searchById(root, taskId);
        if (taskToDelete != null) {
            root = deleteRecursive(root, taskToDelete);
            return true;
        }
        return false;
    }

    private Node deleteRecursive(Node currentRoot, Task task) {
        if (currentRoot == null) {
            return null;
        }

        if (task.getPriority() < currentRoot.task.getPriority()) {
            currentRoot.left = deleteRecursive(currentRoot.left, task);
        } else if (task.getPriority() > currentRoot.task.getPriority()) {
            currentRoot.right = deleteRecursive(currentRoot.right, task);
        } else {
            if (task.getTaskId().equals(currentRoot.task.getTaskId())) {
                // Node to delete found
                if (currentRoot.left == null && currentRoot.right == null) {
                    return null;
                }
                if (currentRoot.right == null) {
                    return currentRoot.left;
                }
                if (currentRoot.left == null) {
                    return currentRoot.right;
                }

                // Node has 2 children, find smallest value in right subtree
                Task smallestTask = findSmallestTask(currentRoot.right);
                currentRoot.task = smallestTask;
                currentRoot.right = deleteRecursive(currentRoot.right, smallestTask);
                return currentRoot;
            } else {
                // Same priority, different ID
                if (task.getTaskId().compareTo(currentRoot.task.getTaskId()) < 0) {
                     currentRoot.left = deleteRecursive(currentRoot.left, task);
                } else {
                     currentRoot.right = deleteRecursive(currentRoot.right, task);
                }
            }
        }
        return currentRoot;
    }

    private Task findSmallestTask(Node root) {
        return root.left == null ? root.task : findSmallestTask(root.left);
    }
    
    public Task search(String taskId) {
        return searchById(root, taskId);
    }

    // Recursive search by ID (Pre-order traversal)
    private Task searchById(Node node, String taskId) {
        if (node == null) return null;
        if (node.task.getTaskId().equals(taskId)) return node.task;
        
        Task leftRes = searchById(node.left, taskId);
        if (leftRes != null) return leftRes;
        return searchById(node.right, taskId);
    }

    // In-order traversal to get tasks sorted by priority (lowest number first)
    public List<Task> getTasksInOrder() {
        List<Task> list = new ArrayList<>();
        inOrderTraversal(root, list);
        return list;
    }

    private void inOrderTraversal(Node node, List<Task> list) {
        if (node != null) {
            inOrderTraversal(node.left, list);
            list.add(node.task);
            inOrderTraversal(node.right, list);
        }
    }
}

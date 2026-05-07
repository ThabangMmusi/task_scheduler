package com.taskscheduler.datastructures;

public class ActionStack {
    
    public static class Action {
        public String type; // "ADD", "DELETE"
        public com.taskscheduler.models.Task task;
        public Action previous;
        
        public Action(String type, com.taskscheduler.models.Task task) {
            this.type = type;
            this.task = task.cloneTask();
        }
    }

    public Action last = null, pb = null, aux = null;

    public void insert(String type, com.taskscheduler.models.Task task) {
        last = new Action(type, task);
        last.previous = aux;
        aux = last;
    }

    public Action delete() {
        if (isEmpty()) return null;
        Action action = aux;
        aux = aux.previous;
        return action;
    }

    public boolean isEmpty() {
        return aux == null;
    }
    

}

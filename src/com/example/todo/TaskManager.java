package com.example.todo;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

import com.example.todo.exceptions.InvalidTaskIdException;

public class TaskManager {
    private TreeMap<Integer, Task> tasks;
    private int curr;

    TaskManager() {
        tasks = new TreeMap<Integer, Task>();
        curr = 0;
    }

    public void addTask(String description) {
        Task task = new Task();
        task.id = curr;
        curr += 1;
        task.description = description;
        task.isDone = false;
        task.createdAt = ZonedDateTime.now();
        // task.createdAt = new Date();

        tasks.put(task.id, task);
    }

    public ArrayList<Task> getAllTasks() {
        ArrayList<Task> arr = new ArrayList<>();
        for(Map.Entry<Integer, Task> tk: tasks.entrySet()) {
            arr.add(new Task(tk.getValue()));
        }

        return arr;
    }

    public void markTaskCompleted(int taskId) throws InvalidTaskIdException {
        Task tk = tasks.get(taskId);
        if(tk == null) {
            throw new InvalidTaskIdException();
        }
        tk.isDone = true;
    }

    public void deleteTask(int taskId) throws InvalidTaskIdException {
        Task tk = tasks.get(taskId);
        if(tk == null) {
            throw new InvalidTaskIdException();
        }
        tasks.remove(taskId);
    }

    public void addStoredTasks(ArrayList<Task> data) {
        data.forEach((Task tk) -> {
            this.tasks.put(tk.id, tk);
            this.curr += 1;
        });
    }
}
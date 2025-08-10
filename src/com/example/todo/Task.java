package com.example.todo;

import java.time.ZonedDateTime;

public class Task {
    Integer id;
    String description;
    boolean isDone;
    ZonedDateTime createdAt;

    public Task() {
        this.id = 0;
        this.description = "";
        this.isDone = false;
        this.createdAt = null;
    }

    public Task(Integer id, String description, boolean isDone, ZonedDateTime createdAt) {
        this.id = id;
        this.description = description;
        this.isDone = isDone;
        this.createdAt = createdAt;
    }

    public Task(Task tk) {
        this.id = tk.id;
        this.description = tk.description;
        this.isDone = tk.isDone;
        this.createdAt = tk.createdAt;
    }
}

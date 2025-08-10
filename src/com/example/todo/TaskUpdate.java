package com.example.todo;

import java.util.ArrayList;

public class TaskUpdate {
    boolean closeConnection;
    ArrayList<Task> arr;

    TaskUpdate(ArrayList<Task> arr, boolean closeConnection) {
        this.arr = new ArrayList<>(arr);
        this.closeConnection = closeConnection;
    }
}

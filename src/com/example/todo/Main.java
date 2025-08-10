package com.example.todo;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class Main {

    public static void main(String[] args) {
        TaskManager taskManager = new TaskManager();

        BlockingQueue<TaskUpdate> taskUpdateQueue = new LinkedBlockingQueue<TaskUpdate>();

        ServerThread serverThread = new ServerThread(taskUpdateQueue);

        try {
            taskManager.addStoredTasks(StorageUtil.retrieveData());
        }
        catch(FileNotFoundException e) {
            e.printStackTrace();
            System.out.println(e.getMessage());
            System.out.println("No Previous Data Found\nProceeding with Clean Slate...\n");
        }
        catch(Exception e) {
            e.printStackTrace();
            System.out.println(e.getMessage());
            System.out.println("No Previous Data Found\nProceeding with Clean Slate...\n");
        }

        Thread storageThread = new Thread(new StorageThread(taskUpdateQueue));
        storageThread.start();

        serverThread.eventLoop(taskManager);
        try {
            taskUpdateQueue.put(new TaskUpdate(new ArrayList<Task>(), true)); // to signal storage thread to shutdown
        }
        catch(Exception e) {
            e.printStackTrace();
            System.out.println(e.getMessage());
        }
    }
}

package com.example.todo;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.concurrent.BlockingQueue;

public class StorageThread implements Runnable {
    private BlockingQueue<TaskUpdate> taskUpdateQueue;

    public StorageThread(BlockingQueue<TaskUpdate> taskUpdateQueue) {
        this.taskUpdateQueue = taskUpdateQueue;
    }

    public void run() {
        while(true) {
            try {
                TaskUpdate taskUpdates = taskUpdateQueue.take();
                if(taskUpdates.closeConnection == true) {
                    break;
                }
                StorageUtil.saveData(taskUpdates.arr);
            }
            catch(InterruptedException e) {
                Thread.currentThread().interrupt(); // Preserve interrupt status
                break;
            }
            catch(FileNotFoundException e) {
                System.out.println("Cannot write to data.bin.\nProceeding without storage...");
            }
            catch(IOException e) {
                System.out.println("Cannot write to data.bin.\nProceeding.");
            }
        }
    }
}

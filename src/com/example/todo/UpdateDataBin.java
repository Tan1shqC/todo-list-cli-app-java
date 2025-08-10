package com.example.todo;

import java.util.ArrayList;

// to write data.bin in the new ZonedDateTime format from the old Date format
public class UpdateDataBin {
    public static void main(String[] args) {
        ArrayList<Task> arr = null;
        try {
            arr = StorageUtil.retrieveData("data1.bin");
        }
        catch(Exception e) {
            e.printStackTrace();
            System.out.println(e.getMessage());
        }

        if(arr == null) {
            return;
        }

        ServerThread.printAllTasks(arr);

        try {
            StorageUtil.saveData(arr);
        }
        catch(Exception e) {
            e.printStackTrace();
            System.out.println(e.getMessage());
        }
    }
}

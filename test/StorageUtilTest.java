package com.example.todo;

import java.time.ZonedDateTime;
import java.util.ArrayList;

public class StorageUtilTest {

    private static int total = 0;
    private static int passed = 0;
    public static void main(String[] args) {
        run("testStringToByteArray", StorageUtilTest::testStringToByteArray);
        run("testSaveData", StorageUtilTest::testSaveData);

        Debug.printf(DebugLevel.LEVEL1, " " + passed + " / " + total + " tests passed.\n");
    }

    private static void run(String name, Runnable test) {
        total++;
        try {
            Debug.printf(DebugLevel.LEVEL1, "Testing " + name + "...\n");
            test.run();
            Debug.printf(DebugLevel.LEVEL1, "✅ " + name + "\n");
            passed++;
        } catch (AssertionError e) {
            Debug.printf(DebugLevel.LEVEL1, "❌ " + name + ": " + e.getMessage() + "\n");
        } catch (Exception e) {
            Debug.printf(DebugLevel.LEVEL1, "❌ " + name + ": threw exception " + e + "\n");
        }
        System.err.printf("\n");
    }

    // public static void main(String[] args) {
    //     try {
    //         test1();
    //     }
    //     catch(Exception e) {
    //         e.printStackTrace();
    //         System.err.println(e.getMessage());
    //     }
    // }
    
    public static void testSaveData() {
        try {
            ArrayList<Task> arr = new ArrayList<>();
            arr.add(new Task(0, "Test this java code", false, ZonedDateTime.now()));
            arr.add(new Task(1, "make an omelet", false, ZonedDateTime.now()));
            arr.add(new Task(2, "Start Learning Spring", false, ZonedDateTime.now()));
            StorageUtil.saveData(arr);
        }
        // catch(FileNotFoundException e) {

        // }
        // catch(IOException e) {

        // }
        catch(Exception e) {
            e.printStackTrace();
            System.err.println(e.getMessage());
        }
    }

    public static void testStringToByteArray() {
        String s1 = "tanishq";
        String s2 = new String(new char[]{(char)0xf186, (char)0x8169});
        StorageUtil.stringToByteArray(s1 + s2);
    }
}

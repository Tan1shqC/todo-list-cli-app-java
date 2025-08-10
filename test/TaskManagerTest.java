package com.example.todo;

import java.util.*;

public class TaskManagerTest {

    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {
        run("testAddTask", TaskManagerTest::testAddTask);
        run("testAddEmptyTask", TaskManagerTest::testAddEmptyTask);
        run("testMarkTaskCompleted", TaskManagerTest::testMarkTaskCompleted);
        run("testMarkInvalidTaskCompleted", TaskManagerTest::testMarkInvalidTaskCompleted);
        run("testDeleteTask", TaskManagerTest::testDeleteTask);
        run("testDeleteInvalidTask", TaskManagerTest::testDeleteInvalidTask);
        run("testMultipleTasksOrdering", TaskManagerTest::testMultipleTasksOrdering);
        run("testImmutableCopy", TaskManagerTest::testImmutableCopy);
        run("testUniqueIds", TaskManagerTest::testUniqueIds);
        run("testTaskCreationDate", TaskManagerTest::testTaskCreationDate);
        run("testAddWhitespaceTask", TaskManagerTest::testAddWhitespaceTask);
        run("testDeleteAlreadyDeletedTask", TaskManagerTest::testDeleteAlreadyDeletedTask);
        run("testMarkAlreadyCompletedTask", TaskManagerTest::testMarkAlreadyCompletedTask);
        run("testManyTasks", TaskManagerTest::testManyTasks);
        run("testNegativeTaskId", TaskManagerTest::testNegativeTaskId);
        run("testLargeTaskId", TaskManagerTest::testLargeTaskId);
        run("testCreationTimestampsIncreasing", TaskManagerTest::testCreationTimestampsIncreasing);

        System.out.println("\n" + passed + " / " + total + " tests passed.");
    }

    private static void run(String name, Runnable test) {
        total++;
        try {
            test.run();
            System.out.println("✅ " + name);
            passed++;
        } catch (AssertionError e) {
            System.out.println("❌ " + name + ": " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ " + name + ": threw exception " + e);
        }
    }

    public static void testAddTask() {
        TaskManager manager = new TaskManager();
        manager.addTask("Test task");
        ArrayList<Task> tasks = manager.getAllTasks();
        assertEqual(1, tasks.size(), "Expected 1 task");
        assertEqual("Test task", tasks.get(0).description, "Wrong task description");
        assertFalse(tasks.get(0).isDone, "Task should be pending");
    }

    public static void testAddEmptyTask() {
        TaskManager manager = new TaskManager();
        manager.addTask("");
        ArrayList<Task> tasks = manager.getAllTasks();
        assertEqual(1, tasks.size(), "Expected 1 task");
        assertEqual("", tasks.get(0).description, "Expected empty description");
    }

    public static void testMarkTaskCompleted() throws InvalidTaskIdException {
        TaskManager manager = new TaskManager();
        manager.addTask("Task");
        manager.markTaskCompleted(0);
        assertTrue(manager.getAllTasks().get(0).isDone, "Task should be marked done");
    }

    public static void testMarkInvalidTaskCompleted() {
        TaskManager manager = new TaskManager();
        try {
            manager.markTaskCompleted(99);
            throw new AssertionError("Expected InvalidTaskIdException");
        } catch (InvalidTaskIdException e) {
            // Expected
        }
    }

    public static void testDeleteTask() throws InvalidTaskIdException {
        TaskManager manager = new TaskManager();
        manager.addTask("To delete");
        manager.deleteTask(0);
        assertEqual(0, manager.getAllTasks().size(), "Task should be deleted");
    }

    public static void testDeleteInvalidTask() {
        TaskManager manager = new TaskManager();
        try {
            manager.deleteTask(1);
            throw new AssertionError("Expected InvalidTaskIdException");
        } catch (InvalidTaskIdException e) {
            // Expected
        }
    }

    public static void testMultipleTasksOrdering() {
        TaskManager manager = new TaskManager();
        manager.addTask("First");
        manager.addTask("Second");
        ArrayList<Task> tasks = manager.getAllTasks();
        assertEqual("First", tasks.get(0).description, "First task mismatch");
        assertEqual("Second", tasks.get(1).description, "Second task mismatch");
    }

    public static void testImmutableCopy() {
        TaskManager manager = new TaskManager();
        manager.addTask("Real");
        ArrayList<Task> tasks = manager.getAllTasks();
        tasks.get(0).description = "Hacked";
        ArrayList<Task> tasks2 = manager.getAllTasks();
        assertEqual("Real", tasks2.get(0).description, "TaskManager returned modifiable copy");
    }

    public static void testUniqueIds() {
        TaskManager manager = new TaskManager();
        manager.addTask("A");
        manager.addTask("B");
        Set<Integer> ids = new HashSet<>();
        for (Task t : manager.getAllTasks()) {
            if (!ids.add(t.id)) {
                throw new AssertionError("Duplicate ID: " + t.id);
            }
        }
    }

    public static void testTaskCreationDate() {
        TaskManager manager = new TaskManager();
        manager.addTask("Check");
        if (manager.getAllTasks().get(0).createdAt == null) {
            throw new AssertionError("Creation date not set");
        }
    }

    public static void testAddWhitespaceTask() {
        TaskManager manager = new TaskManager();
        manager.addTask("   ");
        ArrayList<Task> tasks = manager.getAllTasks();
        assertEqual(1, tasks.size(), "Whitespace task not added");
        assertEqual("   ", tasks.get(0).description, "Whitespace preserved incorrectly");
    }

    public static void testDeleteAlreadyDeletedTask() {
        TaskManager manager = new TaskManager();
        manager.addTask("Task");
        try {
            manager.deleteTask(0);
            manager.deleteTask(0);
            throw new AssertionError("Second delete should fail");
        } catch (InvalidTaskIdException e) {
            // Expected
        }
    }

    public static void testMarkAlreadyCompletedTask() {
        TaskManager manager = new TaskManager();
        manager.addTask("Task");
        try {
            manager.markTaskCompleted(0);
            manager.markTaskCompleted(0); // Should not throw
        } catch (InvalidTaskIdException e) {
            throw new AssertionError("Marking already completed task should not throw");
        }
    }

    public static void testManyTasks() {
        TaskManager manager = new TaskManager();
        for (int i = 0; i < 10_000; i++) {
            manager.addTask("Task " + i);
        }
        ArrayList<Task> tasks = manager.getAllTasks();
        assertEqual(10_000, tasks.size(), "Expected 10,000 tasks");
        assertEqual("Task 9999", tasks.get(9999).description, "Last task mismatch");
    }

    public static void testNegativeTaskId() {
        TaskManager manager = new TaskManager();
        try {
            manager.markTaskCompleted(-1);
            throw new AssertionError("Negative task ID should fail");
        } catch (InvalidTaskIdException e) {
            // Expected
        }
    }

    public static void testLargeTaskId() {
        TaskManager manager = new TaskManager();
        try {
            manager.deleteTask(Integer.MAX_VALUE);
            throw new AssertionError("Large task ID should fail");
        } catch (InvalidTaskIdException e) {
            // Expected
        }
    }

    public static void testCreationTimestampsIncreasing() {
        TaskManager manager = new TaskManager();
        for (int i = 0; i < 5; i++) {
            manager.addTask("T" + i);
            try { Thread.sleep(1); } catch (InterruptedException ignored) {}
        }
        ArrayList<Task> tasks = manager.getAllTasks();
        for (int i = 1; i < tasks.size(); i++) {
            if (!tasks.get(i).createdAt.isAfter(tasks.get(i - 1).createdAt)) {
                throw new AssertionError("Timestamps not strictly increasing");
            }
        }
    }


    // ---------- Assertion Helpers ----------
    private static void assertEqual(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " (expected: " + expected + ", actual: " + actual + ")");
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }
}

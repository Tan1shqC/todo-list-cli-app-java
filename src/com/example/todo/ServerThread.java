package com.example.todo;

import java.util.InputMismatchException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.concurrent.BlockingQueue;

public class ServerThread {

    private static final int ADD_TASK              = 1;
    private static final int VIEW_TASK             = 2;
    private static final int MARK_TASK_COMPLETED   = 3;
    private static final int DELETE_TASK           = 4;
    private static final int EXIT_PROGRAM          = 5;

    private BlockingQueue<TaskUpdate> taskUpdateQueue;

    public ServerThread(BlockingQueue<TaskUpdate> taskUpdateQueue) {
        this.taskUpdateQueue = taskUpdateQueue;
    }


    public void eventLoop(TaskManager taskManager) {
        Scanner scanner = new Scanner(System.in);

        while(true) {
            int option = VIEW_TASK; 
            System.out.print("=== TODO List ===\n" + //
                                "1. Add Task\n" + //
                                "2. View Tasks\n" + //
                                "3. Mark Task Complete\n" + //
                                "4. Delete Task\n" + //
                                "5. Exit\n" + //
                                "Choose an option: ");
            
            // what this really does is every part of interactive process is done line by line
            // here part means first taking type of command and then the desciption and then something else if required
            // if the stream contain "1 Create Support for non-interactive list creation" only 1 will be considered and will prompt again for description
            try {
                option = scanner.nextInt();
                scanner.nextLine();
            }
            catch(InputMismatchException e) {
                scanner.nextLine();
                continue;
            }
            catch(NoSuchElementException e) {
                e.printStackTrace();
                System.out.println(e.getMessage());
                scanner.close();
                break;
            }
            catch(IllegalStateException e) {
                e.printStackTrace();
                System.out.println(e.getMessage());
                scanner.close();
                break;
            }

            try {
                if(option == ADD_TASK) {
                    System.out.println("Task Description: ");
                    String description = scanner.nextLine();
                    taskManager.addTask(description);
                }
                else if(option == VIEW_TASK) {
                    printAllTasks(taskManager.getAllTasks());
                }
                else if(option == MARK_TASK_COMPLETED) {
                    printAllTasks(taskManager.getAllTasks());

                    System.out.println("Enter Task Id to Mark as Completed: ");
                    int taskId = scanner.nextInt();
                    scanner.nextLine();

                    taskManager.markTaskCompleted(taskId);
                }
                else if(option == DELETE_TASK) {
                    printAllTasks(taskManager.getAllTasks());
                    System.out.println("Enter Task Id to Terminate: ");
                    int taskId = scanner.nextInt();
                    scanner.nextLine();

                    taskManager.deleteTask(taskId);
                }
                else if(option == EXIT_PROGRAM) {
                    break;
                }
                else {
                    System.out.println("Invalid Input");
                }

            }
            catch(InputMismatchException e) {
                // this part is only reaching during invalid getInt during taking input for details of the command
                // this just takes user back to picking command
                scanner.nextLine();
                continue;
            }
            catch(NoSuchElementException e) {
                e.printStackTrace();
                System.out.println(e.getMessage());
                scanner.close();
                break;
            }
            catch(IllegalStateException e) {
                e.printStackTrace();
                System.out.println(e.getMessage());
                scanner.close();
                break;
            }

            if(stateChanged(option)) {
                try {
                    // send data to StorageThread
                    taskUpdateQueue.put(new TaskUpdate(taskManager.getAllTasks(), false));
                }
                catch(Exception e) {
    
                }
            }
        }

        scanner.close();
    }

    public static boolean stateChanged(int option) {
        return (option == ADD_TASK || option == MARK_TASK_COMPLETED || option == DELETE_TASK);
    }

    public static void printAllTasks(List<Task> tasks) {
        System.out.println("-----------------------------\n");
        tasks.forEach(ServerThread::printSingleTask);
        System.out.println("\n-----------------------------");
    }
    
    public static void printSingleTask(Task tk) {
        System.out.println("\nTask Id: " + tk.id + 
                            "\nDescription: " + tk.description + 
                            "\nStatus: " + (tk.isDone ? "Complete" : "Pending") +
                            "\nCreated At: " + DateFormatUtil.toStandardString(tk.createdAt) + "\n");
    }
}

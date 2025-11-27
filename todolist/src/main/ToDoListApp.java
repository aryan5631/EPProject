package main;

import model.Task;
import model.User;
import service.TaskService;
import service.UserService;
import service.ReminderThread;
import util.CustomExceptions.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class ToDoListApp {
    private static TaskService taskService;
    private static UserService userService;
    private static Scanner scanner;
    private static User currentUser;
    private static Thread reminderThread;

    public static void main(String[] args) {
        taskService = new TaskService();
        userService = new UserService();
        scanner = new Scanner(System.in);

        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║   Welcome to ToDo List Manager         ║");
        System.out.println("╚════════════════════════════════════════╝");

        // Start reminder thread
        ReminderThread reminderTask = new ReminderThread(taskService);
        reminderThread = new Thread(reminderTask);
        reminderThread.start();

        try {
            if (!authenticateUser()) {
                return;
            }

            boolean running = true;
            while (running) {
                displayMenu();
                int choice = getIntInput("Enter your choice: ");

                try {
                    switch (choice) {
                        case 1: addNewTask(); break;
                        case 2: viewAllTasks(); break;
                        case 3: viewTasksByStatus(); break;
                        case 4: viewTasksByPriority(); break;
                        case 5: viewTasksByCategory(); break;
                        case 6: updateTaskStatus(); break;
                        case 7: deleteTask(); break;
                        case 8: generateReport(); break;
                        case 9: 
                            running = false;
                            System.out.println("Thank you for using ToDo List Manager!");
                            break;
                        default:
                            System.out.println("Invalid choice. Please try again.");
                    }
                } catch (Exception e) {
                    System.err.println("Error: " + e.getMessage());
                }
            }
        } finally {
            reminderTask.stop();
            scanner.close();
        }
    }

    private static boolean authenticateUser() {
        System.out.println("\n1. Login");
        System.out.println("2. Register");
        int choice = getIntInput("Choose option: ");

        try {
            if (choice == 1) {
                System.out.print("Username: ");
                String username = scanner.nextLine();
                System.out.print("Password: ");
                String password = scanner.nextLine();
                currentUser = userService.login(username, password);
                System.out.println("Login successful! Welcome, " + currentUser.getUsername());
                return true;
            } else if (choice == 2) {
                System.out.print("Username: ");
                String username = scanner.nextLine();
                System.out.print("Password: ");
                String password = scanner.nextLine();
                System.out.print("Email: ");
                String email = scanner.nextLine();
                currentUser = userService.registerUser(username, password, email);
                System.out.println("Registration successful! Welcome, " + currentUser.getUsername());
                return true;
            }
        } catch (UserNotFoundException | DuplicateUserException e) {
            System.err.println("Authentication failed: " + e.getMessage());
        }
        return false;
    }

    private static void displayMenu() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║           MAIN MENU                    ║");
        System.out.println("╠════════════════════════════════════════╣");
        System.out.println("║ 1. Add New Task                        ║");
        System.out.println("║ 2. View All Tasks                      ║");
        System.out.println("║ 3. View Tasks by Status                ║");
        System.out.println("║ 4. View Tasks by Priority              ║");
        System.out.println("║ 5. View Tasks by Category              ║");
        System.out.println("║ 6. Update Task Status                  ║");
        System.out.println("║ 7. Delete Task                         ║");
        System.out.println("║ 8. Generate Report                     ║");
        System.out.println("║ 9. Exit                                ║");
        System.out.println("╚════════════════════════════════════════╝");
    }

    private static void addNewTask() {
        try {
            System.out.print("Task Title: ");
            String title = scanner.nextLine();
            
            System.out.print("Description: ");
            String description = scanner.nextLine();
            
            System.out.print("Priority (HIGH/MEDIUM/LOW): ");
            String priority = scanner.nextLine().toUpperCase();
            
            System.out.print("Category: ");
            String category = scanner.nextLine();
            
            System.out.print("Due Date (yyyy-MM-dd HH:mm): ");
            String dueDateStr = scanner.nextLine();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            LocalDateTime dueDate = LocalDateTime.parse(dueDateStr, formatter);
            
            Task task = taskService.addTask(title, description, priority, dueDate, category);
            System.out.println("✓ Task added successfully! ID: " + task.getId());
        } catch (InvalidTaskDataException e) {
            System.err.println("Failed to add task: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Invalid input format: " + e.getMessage());
        }
    }

    private static void viewAllTasks() {
        List<Task> tasks = taskService.getAllTasks();
        displayTasks(tasks);
    }

    private static void viewTasksByStatus() {
        System.out.print("Enter status (PENDING/IN_PROGRESS/COMPLETED): ");
        String status = scanner.nextLine().toUpperCase();
        List<Task> tasks = taskService.getTasksByStatus(status);
        displayTasks(tasks);
    }

    private static void viewTasksByPriority() {
        System.out.print("Enter priority (HIGH/MEDIUM/LOW): ");
        String priority = scanner.nextLine().toUpperCase();
        List<Task> tasks = taskService.getTasksByPriority(priority);
        displayTasks(tasks);
    }

    private static void viewTasksByCategory() {
        System.out.print("Enter category: ");
        String category = scanner.nextLine();
        List<Task> tasks = taskService.getTasksByCategory(category);
        displayTasks(tasks);
    }

    private static void updateTaskStatus() {
        try {
            int id = getIntInput("Enter Task ID: ");
            System.out.print("New Status (PENDING/IN_PROGRESS/COMPLETED): ");
            String status = scanner.nextLine().toUpperCase();
            taskService.updateTask(id, status);
            System.out.println("✓ Task updated successfully!");
        } catch (TaskNotFoundException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void deleteTask() {
        try {
            int id = getIntInput("Enter Task ID to delete: ");
            taskService.deleteTask(id);
            System.out.println("✓ Task deleted successfully!");
        } catch (TaskNotFoundException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void generateReport() {
        List<Task> allTasks = taskService.getAllTasks();
        long pending = allTasks.stream().filter(t -> t.getStatus().equals("PENDING")).count();
        long inProgress = allTasks.stream().filter(t -> t.getStatus().equals("IN_PROGRESS")).count();
        long completed = allTasks.stream().filter(t -> t.getStatus().equals("COMPLETED")).count();
        
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║           TASK REPORT                  ║");
        System.out.println("╠════════════════════════════════════════╣");
        System.out.println("║ Total Tasks: " + allTasks.size());
        System.out.println("║ Pending: " + pending);
        System.out.println("║ In Progress: " + inProgress);
        System.out.println("║ Completed: " + completed);
        System.out.println("╚════════════════════════════════════════╝");
    }

    private static void displayTasks(List<Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }
        
        System.out.println("\n" + "=".repeat(120));
        System.out.printf("%-5s %-20s %-15s %-15s %-20s %-15s%n", 
                         "ID", "Title", "Priority", "Status", "Due Date", "Category");
        System.out.println("=".repeat(120));
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Task task : tasks) {
            System.out.printf("%-5d %-20s %-15s %-15s %-20s %-15s%n",
                task.getId(),
                task.getTitle().length() > 20 ? task.getTitle().substring(0, 17) + "..." : task.getTitle(),
                task.getPriority(),
                task.getStatus(),
                task.getDueDate().format(formatter),
                task.getCategory());
        }
        System.out.println("=".repeat(120));
    }

    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            scanner.next();
            System.out.print("Invalid input. " + prompt);
        }
        int value = scanner.nextInt();
        scanner.nextLine(); // consume newline
        return value;
    }
}

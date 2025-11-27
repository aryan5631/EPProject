package service;

import model.Task;
import util.CustomExceptions.*;
import util.FileManager;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class TaskService {
    private static final String TASKS_FILE = "data/tasks.csv";
    private HashMap<Integer, Task> tasks;
    private int nextId;

    public TaskService() {
        tasks = new HashMap<>();
        nextId = 1;
        loadTasks();
    }

    private void loadTasks() {
        try {
            List<String> lines = FileManager.readFile(TASKS_FILE);
            DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
            
            for (String line : lines) {
                String[] parts = line.split(",");
                if (parts.length == 8) {
                    int id = Integer.parseInt(parts[0]);
                    Task task = new Task(
                        id,
                        parts[1],
                        parts[2],
                        parts[3],
                        parts[4],
                        LocalDateTime.parse(parts[5], formatter),
                        LocalDateTime.parse(parts[6], formatter),
                        parts[7]
                    );
                    tasks.put(id, task);
                    if (id >= nextId) {
                        nextId = id + 1;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading tasks: " + e.getMessage());
        }
    }

    private void saveTasks() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Task task : tasks.values()) {
            lines.add(task.toCSV());
        }
        FileManager.writeFile(TASKS_FILE, lines);
    }

    public Task addTask(String title, String description, String priority, 
                       LocalDateTime dueDate, String category) throws InvalidTaskDataException {
        try {
            if (title == null || title.trim().isEmpty()) {
                throw new InvalidTaskDataException("Task title cannot be empty");
            }
            
            Task task = new Task(nextId++, title, description, priority, 
                               "PENDING", LocalDateTime.now(), dueDate, category);
            tasks.put(task.getId(), task);
            saveTasks();
            return task;
        } catch (IOException e) {
            throw new InvalidTaskDataException("Failed to save task: " + e.getMessage());
        }
    }

    public void updateTask(int id, String status) throws TaskNotFoundException {
        Task task = tasks.get(id);
        if (task == null) {
            throw new TaskNotFoundException("Task with ID " + id + " not found");
        }
        task.setStatus(status);
        try {
            saveTasks();
        } catch (IOException e) {
            System.err.println("Error saving tasks: " + e.getMessage());
        }
    }

    public void deleteTask(int id) throws TaskNotFoundException {
        if (!tasks.containsKey(id)) {
            throw new TaskNotFoundException("Task with ID " + id + " not found");
        }
        tasks.remove(id);
        try {
            saveTasks();
        } catch (IOException e) {
            System.err.println("Error saving tasks: " + e.getMessage());
        }
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks.values());
    }

    public List<Task> getTasksByStatus(String status) {
        return tasks.values().stream()
                .filter(task -> task.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
    }

    public List<Task> getTasksByPriority(String priority) {
        return tasks.values().stream()
                .filter(task -> task.getPriority().equalsIgnoreCase(priority))
                .collect(Collectors.toList());
    }

    public List<Task> getTasksByCategory(String category) {
        return tasks.values().stream()
                .filter(task -> task.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    public Task getTaskById(int id) throws TaskNotFoundException {
        Task task = tasks.get(id);
        if (task == null) {
            throw new TaskNotFoundException("Task with ID " + id + " not found");
        }
        return task;
    }
}

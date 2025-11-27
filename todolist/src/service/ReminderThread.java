package service;

import model.Task;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class ReminderThread implements Runnable {
    private TaskService taskService;
    private volatile boolean running = true;

    public ReminderThread(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public void run() {
        System.out.println("Reminder thread started...");
        while (running) {
            try {
                checkDueTasks();
                Thread.sleep(60000); // Check every minute
            } catch (InterruptedException e) {
                System.out.println("Reminder thread interrupted");
                break;
            }
        }
    }

    private void checkDueTasks() {
        List<Task> pendingTasks = taskService.getTasksByStatus("PENDING");
        LocalDateTime now = LocalDateTime.now();

        for (Task task : pendingTasks) {
            long hoursUntilDue = ChronoUnit.HOURS.between(now, task.getDueDate());
            
            if (hoursUntilDue <= 24 && hoursUntilDue > 0) {
                System.out.println("\n⚠️ REMINDER: Task '" + task.getTitle() + 
                                 "' is due in " + hoursUntilDue + " hours!");
            } else if (hoursUntilDue <= 0) {
                System.out.println("\n🚨 OVERDUE: Task '" + task.getTitle() + "' is overdue!");
            }
        }
    }

    public void stop() {
        running = false;
    }
}

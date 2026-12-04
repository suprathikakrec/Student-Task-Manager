package com.taskflow.service;

import com.taskflow.dao.TaskDAO;
import com.taskflow.model.PersonalTask;
import com.taskflow.model.StudyTask;
import com.taskflow.model.Task;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * OOP Concept: Interface Implementation & Polymorphism
 * Implements TaskService and delegates persistence to TaskDAO.
 */
@Service
public class TaskServiceImpl implements TaskService {

    private static final Set<String> VALID_PRIORITIES = Set.of("High", "Medium", "Low");

    private final TaskDAO taskDAO;

    public TaskServiceImpl(TaskDAO taskDAO) {
        this.taskDAO = taskDAO;
    }

    @Override
    public List<Task> getTasksForStudent(int studentId) throws SQLException {
        return taskDAO.findAllByStudentId(studentId);
    }

    @Override
    public Task createTask(int studentId, String title, String subject, String taskType,
                           LocalDate dueDate, String priority) throws SQLException {
        Task task = buildTask(0, studentId, title, subject, taskType, dueDate, priority, false);
        return taskDAO.insertTask(task);
    }

    @Override
    public Task updateTask(int taskId, int studentId, String title, String subject, String taskType,
                           LocalDate dueDate, String priority, boolean done) throws SQLException {
        Task task = buildTask(taskId, studentId, title, subject, taskType, dueDate, priority, done);
        boolean updated = taskDAO.updateTask(task);
        return updated ? task : null;
    }

    @Override
    public boolean updateTaskDone(int taskId, int studentId, boolean done) throws SQLException {
        return taskDAO.updateTaskDone(taskId, studentId, done);
    }

    @Override
    public boolean deleteTask(int taskId, int studentId) throws SQLException {
        return taskDAO.deleteTask(taskId, studentId);
    }

    /**
     * Validates inputs and constructs either a StudyTask or PersonalTask (Polymorphism).
     */
    private Task buildTask(int taskId, int studentId, String title, String subject,
                           String taskType, LocalDate dueDate, String priority, boolean done) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title is required.");
        }
        if (subject == null || subject.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject is required.");
        }
        if (dueDate == null) {
            throw new IllegalArgumentException("Due date is required.");
        }

        String normalizedPriority = normalizePriority(priority);
        String cleanTitle = title.trim();
        String cleanSubject = subject.trim();

        // Polymorphism: return the specific subclass matching the task category
        if ("Personal".equalsIgnoreCase(taskType)) {
            return new PersonalTask(taskId, studentId, cleanTitle, cleanSubject, dueDate, normalizedPriority, done);
        }
        return new StudyTask(taskId, studentId, cleanTitle, cleanSubject, dueDate, normalizedPriority, done);
    }

    private String normalizePriority(String priority) {
        if (priority != null) {
            for (String allowed : VALID_PRIORITIES) {
                if (allowed.equalsIgnoreCase(priority.trim())) {
                    return allowed;
                }
            }
        }
        return "Medium";
    }
}

package com.taskflow.controller;

import com.taskflow.model.Task;
import com.taskflow.service.TaskService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for task CRUD operations (/api/tasks).
 * Every endpoint checks HttpSession so students only access their own tasks.
 */
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * Lists all tasks owned by the currently signed-in student.
     */
    @GetMapping
    public ResponseEntity<?> listTasks(HttpSession session) {
        Integer studentId = getLoggedInStudentId(session);
        if (studentId == null) {
            return unauthorized();
        }
        try {
            List<Task> tasks = taskService.getTasksForStudent(studentId);
            return ResponseEntity.ok(tasks);
        } catch (SQLException e) {
            return serverError("Unable to load tasks from MySQL.");
        }
    }

    /**
     * Creates a new StudyTask or PersonalTask for the signed-in student.
     */
    @PostMapping
    public ResponseEntity<?> addTask(@RequestBody Map<String, Object> body, HttpSession session) {
        Integer studentId = getLoggedInStudentId(session);
        if (studentId == null) {
            return unauthorized();
        }
        try {
            TaskRequest req = parseRequest(body);
            Task created = taskService.createTask(
                    studentId, req.title, req.subject, req.taskType, req.dueDate, req.priority
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException | DateTimeParseException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            return serverError("Unable to save the new task.");
        }
    }

    /**
     * Edits an existing task owned by the signed-in student.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(@PathVariable("id") int taskId,
                                        @RequestBody Map<String, Object> body,
                                        HttpSession session) {
        Integer studentId = getLoggedInStudentId(session);
        if (studentId == null) {
            return unauthorized();
        }
        try {
            TaskRequest req = parseRequest(body);
            Task updated = taskService.updateTask(
                    taskId, studentId, req.title, req.subject, req.taskType, req.dueDate, req.priority, req.done
            );
            if (updated == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Task not found."));
            }
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException | DateTimeParseException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (SQLException e) {
            return serverError("Unable to update the task.");
        }
    }

    /**
     * Marks a task as done or pending.
     */
    @PatchMapping("/{id}/done")
    public ResponseEntity<?> setTaskDone(@PathVariable("id") int taskId,
                                         @RequestBody Map<String, Object> body,
                                         HttpSession session) {
        Integer studentId = getLoggedInStudentId(session);
        if (studentId == null) {
            return unauthorized();
        }
        boolean done = Boolean.TRUE.equals(body.get("done"));
        try {
            boolean updated = taskService.updateTaskDone(taskId, studentId, done);
            if (!updated) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Task not found."));
            }
            return ResponseEntity.ok(Map.of("id", taskId, "done", done));
        } catch (SQLException e) {
            return serverError("Unable to update task status.");
        }
    }

    /**
     * Deletes a task owned by the signed-in student.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable("id") int taskId, HttpSession session) {
        Integer studentId = getLoggedInStudentId(session);
        if (studentId == null) {
            return unauthorized();
        }
        try {
            boolean deleted = taskService.deleteTask(taskId, studentId);
            if (!deleted) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Task not found."));
            }
            return ResponseEntity.ok(Map.of("deleted", true));
        } catch (SQLException e) {
            return serverError("Unable to delete task.");
        }
    }

    private Integer getLoggedInStudentId(HttpSession session) {
        Object id = session.getAttribute(AuthController.SESSION_STUDENT_ID);
        return (id instanceof Integer) ? (Integer) id : null;
    }

    private ResponseEntity<Map<String, String>> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Please log in first."));
    }

    private ResponseEntity<Map<String, String>> serverError(String message) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", message));
    }

    private TaskRequest parseRequest(Map<String, Object> body) {
        String title = asString(body.get("title"));
        String subject = asString(body.get("subject"));
        String taskType = asString(body.get("taskType"));
        String priority = asString(body.get("priority"));
        String dueDateStr = asString(body.get("dueDate"));
        boolean done = Boolean.TRUE.equals(body.get("done"));

        if (dueDateStr.isEmpty()) {
            throw new IllegalArgumentException("Please choose a due date.");
        }
        LocalDate dueDate = LocalDate.parse(dueDateStr);
        return new TaskRequest(title, subject, taskType, dueDate, priority, done);
    }

    private String asString(Object value) {
        return value == null ? "" : value.toString().trim();
    }

    private record TaskRequest(String title, String subject, String taskType,
                               LocalDate dueDate, String priority, boolean done) {
    }
}

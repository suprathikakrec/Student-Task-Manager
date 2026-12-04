package com.taskflow.service;

import com.taskflow.model.Task;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * OOP Concept: Interface
 * Defines the business operations for managing student tasks.
 * Implemented by TaskServiceImpl.
 */
public interface TaskService {

    List<Task> getTasksForStudent(int studentId) throws SQLException;

    Task createTask(int studentId, String title, String subject, String taskType,
                    LocalDate dueDate, String priority) throws SQLException;

    Task updateTask(int taskId, int studentId, String title, String subject, String taskType,
                    LocalDate dueDate, String priority, boolean done) throws SQLException;

    boolean updateTaskDone(int taskId, int studentId, boolean done) throws SQLException;

    boolean deleteTask(int taskId, int studentId) throws SQLException;
}

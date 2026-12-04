package com.taskflow.dao;

import com.taskflow.model.PersonalTask;
import com.taskflow.model.StudyTask;
import com.taskflow.model.Task;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for the 'tasks' table.
 * All SQL queries use JDBC PreparedStatement and filter by student_id for security.
 */
@Repository
public class TaskDAO {

    private final DataSource dataSource;

    public TaskDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Fetches all tasks belonging to the given student, ordered by completion status and due date.
     */
    public List<Task> findAllByStudentId(int studentId) throws SQLException {
        String sql = "SELECT id, student_id, title, subject, task_type, due_date, priority, done "
                   + "FROM tasks WHERE student_id = ? ORDER BY done ASC, due_date ASC, id DESC";
        List<Task> tasks = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tasks.add(mapRowToTask(rs));
                }
            }
        }
        return tasks;
    }

    /**
     * Inserts a new task into MySQL and returns it with the generated ID.
     */
    public Task insertTask(Task task) throws SQLException {
        String sql = "INSERT INTO tasks (student_id, title, subject, task_type, due_date, priority, done) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, task.getStudentId());
            ps.setString(2, task.getTitle());
            ps.setString(3, task.getSubject());
            ps.setString(4, task.getTaskType());
            ps.setDate(5, Date.valueOf(task.getDueDate()));
            ps.setString(6, task.getPriority());
            ps.setBoolean(7, task.isDone());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    task.setId(keys.getInt(1));
                }
            }
            return task;
        }
    }

    /**
     * Updates an existing task only if it belongs to the logged-in student.
     */
    public boolean updateTask(Task task) throws SQLException {
        String sql = "UPDATE tasks SET title = ?, subject = ?, task_type = ?, due_date = ?, priority = ?, done = ? "
                   + "WHERE id = ? AND student_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, task.getTitle());
            ps.setString(2, task.getSubject());
            ps.setString(3, task.getTaskType());
            ps.setDate(4, Date.valueOf(task.getDueDate()));
            ps.setString(5, task.getPriority());
            ps.setBoolean(6, task.isDone());
            ps.setInt(7, task.getId());
            ps.setInt(8, task.getStudentId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Updates only the 'done' status of a task belonging to the logged-in student.
     */
    public boolean updateTaskDone(int taskId, int studentId, boolean done) throws SQLException {
        String sql = "UPDATE tasks SET done = ? WHERE id = ? AND student_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, done);
            ps.setInt(2, taskId);
            ps.setInt(3, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Deletes a task only if it belongs to the logged-in student.
     */
    public boolean deleteTask(int taskId, int studentId) throws SQLException {
        String sql = "DELETE FROM tasks WHERE id = ? AND student_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, taskId);
            ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Helper method that instantiates StudyTask or PersonalTask (Polymorphism)
     * based on the task_type stored in the database.
     */
    private Task mapRowToTask(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int studentId = rs.getInt("student_id");
        String title = rs.getString("title");
        String subject = rs.getString("subject");
        String taskType = rs.getString("task_type");
        LocalDate dueDate = rs.getDate("due_date").toLocalDate();
        String priority = rs.getString("priority");
        boolean done = rs.getBoolean("done");

        if ("Personal".equalsIgnoreCase(taskType)) {
            return new PersonalTask(id, studentId, title, subject, dueDate, priority, done);
        }
        return new StudyTask(id, studentId, title, subject, dueDate, priority, done);
    }
}

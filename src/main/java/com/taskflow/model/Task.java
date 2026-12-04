package com.taskflow.model;

import java.time.LocalDate;

/**
 * OOP Concept: Class, Encapsulation & Base Class for Inheritance/Polymorphism
 * Represents a general student task. Subclasses (StudyTask, PersonalTask) extend this class.
 */
public class Task {

    // Encapsulation: private fields protected by getters and setters
    private int id;
    private int studentId;
    private String title;
    private String subject;
    private String taskType; // "Study" or "Personal"
    private LocalDate dueDate;
    private String priority; // "High", "Medium", or "Low"
    private boolean done;

    // Default constructor
    public Task() {
    }

    // Parameterized constructor
    public Task(int id, int studentId, String title, String subject,
                String taskType, LocalDate dueDate, String priority, boolean done) {
        this.id = id;
        this.studentId = studentId;
        this.title = title;
        this.subject = subject;
        this.taskType = taskType;
        this.dueDate = dueDate;
        this.priority = priority;
        this.done = done;
    }

    /**
     * OOP Concept: Polymorphism (Base Method)
     * Subclasses override getPriorityLabel() to provide category-specific priority labels.
     * Note: Jackson serializes this getter automatically into JSON as "priorityLabel".
     */
    public String getPriorityLabel() {
        return "General Priority: " + (priority != null ? priority : "Medium");
    }

    // Getters and Setters (Encapsulation)
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }
}

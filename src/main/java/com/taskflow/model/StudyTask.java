package com.taskflow.model;

import java.time.LocalDate;

/**
 * OOP Concept: Inheritance & Polymorphism
 * StudyTask extends Task to represent academic tasks (assignments, exams, projects).
 */
public class StudyTask extends Task {

    public StudyTask() {
        super();
        setTaskType("Study");
    }

    public StudyTask(int id, int studentId, String title, String subject,
                     LocalDate dueDate, String priority, boolean done) {
        // Call parent Task constructor (Inheritance)
        super(id, studentId, title, subject, "Study", dueDate, priority, done);
    }

    /**
     * OOP Concept: Polymorphism (Method Overriding)
     * Overrides getPriorityLabel() from Task to provide a study-specific label.
     */
    @Override
    public String getPriorityLabel() {
        String level = getPriority() != null ? getPriority() : "Medium";
        return switch (level) {
            case "High" -> "Exam / Deadline Focus (High)";
            case "Low" -> "Background Reading (Low)";
            default -> "Coursework Priority (Medium)";
        };
    }
}

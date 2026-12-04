package com.taskflow.model;

import java.time.LocalDate;

/**
 * OOP Concept: Inheritance & Polymorphism
 * PersonalTask extends Task to represent non-academic student tasks (clubs, errands, habits).
 */
public class PersonalTask extends Task {

    public PersonalTask() {
        super();
        setTaskType("Personal");
    }

    public PersonalTask(int id, int studentId, String title, String subject,
                        LocalDate dueDate, String priority, boolean done) {
        // Call parent Task constructor (Inheritance)
        super(id, studentId, title, subject, "Personal", dueDate, priority, done);
    }

    /**
     * OOP Concept: Polymorphism (Method Overriding)
     * Overrides getPriorityLabel() from Task to provide a personal-task-specific label.
     */
    @Override
    public String getPriorityLabel() {
        String level = getPriority() != null ? getPriority() : "Medium";
        return switch (level) {
            case "High" -> "Urgent Personal (High)";
            case "Low" -> "Flexible Personal (Low)";
            default -> "Personal Goal (Medium)";
        };
    }
}

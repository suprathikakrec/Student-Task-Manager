package com.taskflow.model;

/**
 * OOP Concept: Class & Encapsulation
 * Represents a registered student user.
 * All fields are private and accessed only through public getters and setters.
 */
public class Student {

    // Encapsulation: private fields hide internal state from direct external access
    private int id;
    private String name;
    private String email;
    private String passwordHash;

    // Default constructor
    public Student() {
    }

    // Parameterized constructor for creating a new student object
    public Student(int id, String name, String email, String passwordHash) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    // Getters and Setters (Encapsulation)
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}

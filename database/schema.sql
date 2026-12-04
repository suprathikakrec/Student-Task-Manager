-- ============================================================
-- TaskFlow - Student Task Manager Database Script (MySQL)
-- Run this script once in MySQL Workbench or MySQL Shell
-- ============================================================

-- 1. Create and select the taskdb database
CREATE DATABASE IF NOT EXISTS taskdb
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE taskdb;

-- 2. Students table: stores registered student accounts
--    Passwords are stored as salted SHA-256 hashes (never plain text)
CREATE TABLE IF NOT EXISTS students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Tasks table: stores tasks belonging to each student
--    student_id links every task to its owner via a foreign key
CREATE TABLE IF NOT EXISTS tasks (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    title VARCHAR(200) NOT NULL,
    subject VARCHAR(120) NOT NULL,
    task_type VARCHAR(20) NOT NULL DEFAULT 'Study',   -- 'Study' or 'Personal'
    due_date DATE NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'Medium',   -- 'High', 'Medium', or 'Low'
    done BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tasks_student
        FOREIGN KEY (student_id) REFERENCES students(id)
        ON DELETE CASCADE
);

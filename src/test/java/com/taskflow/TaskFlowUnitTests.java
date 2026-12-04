package com.taskflow;

import com.taskflow.model.PersonalTask;
import com.taskflow.model.Student;
import com.taskflow.model.StudyTask;
import com.taskflow.model.Task;
import com.taskflow.util.PasswordUtil;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying OOP inheritance/polymorphism, encapsulation, and password hashing.
 */
class TaskFlowUnitTests {

    @Test
    void testPolymorphicPriorityLabels() {
        Task study = new StudyTask(1, 10, "OS Lab", "Operating Systems", LocalDate.now(), "High", false);
        Task personal = new PersonalTask(2, 10, "Buy Notebooks", "Errands", LocalDate.now(), "Low", false);

        assertEquals("Study", study.getTaskType());
        assertEquals("Personal", personal.getTaskType());
        assertEquals("Exam / Deadline Focus (High)", study.getPriorityLabel());
        assertEquals("Flexible Personal (Low)", personal.getPriorityLabel());
    }

    @Test
    void testStudentEncapsulation() {
        Student student = new Student();
        student.setId(5);
        student.setName("Riya");
        student.setEmail("riya@college.edu");
        student.setPasswordHash("salt:hash");

        assertEquals(5, student.getId());
        assertEquals("Riya", student.getName());
        assertEquals("riya@college.edu", student.getEmail());
        assertEquals("salt:hash", student.getPasswordHash());
    }

    @Test
    void testPasswordHashingAndVerification() {
        String hash1 = PasswordUtil.hashPassword("secret123");
        String hash2 = PasswordUtil.hashPassword("secret123");

        // Random salt ensures identical passwords produce different stored hashes
        assertNotEquals(hash1, hash2);
        assertTrue(PasswordUtil.verifyPassword("secret123", hash1));
        assertTrue(PasswordUtil.verifyPassword("secret123", hash2));
        assertFalse(PasswordUtil.verifyPassword("wrongpass", hash1));
    }
}

package com.taskflow.controller;

import com.taskflow.dao.StudentDAO;
import com.taskflow.model.Student;
import com.taskflow.util.PasswordUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.Map;

/**
 * REST Controller handling student registration, login, logout, and session checks.
 * Stores the logged-in studentId and name in HttpSession.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public static final String SESSION_STUDENT_ID = "studentId";
    public static final String SESSION_STUDENT_NAME = "studentName";
    public static final String SESSION_STUDENT_EMAIL = "studentEmail";

    private final StudentDAO studentDAO;

    public AuthController(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }

    /**
     * Registers a new student account with a hashed password.
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> body,
                                                        HttpSession session) {
        String name = trim(body.get("name"));
        String email = trim(body.get("email")).toLowerCase();
        String password = body.get("password");

        if (name.isEmpty() || email.isEmpty() || password == null || password.length() < 6) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Please enter your name, a valid email, and a password of at least 6 characters."
            ));
        }

        try {
            if (studentDAO.existsByEmail(email)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                        "error", "An account with this email already exists."
                ));
            }

            // Hash password before saving to MySQL
            String hashedPassword = PasswordUtil.hashPassword(password);
            Student student = new Student(0, name, email, hashedPassword);
            studentDAO.createStudent(student);

            storeSession(session, student);
            return ResponseEntity.status(HttpStatus.CREATED).body(studentPayload(student));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Database error while registering. Please check your MySQL connection."
            ));
        }
    }

    /**
     * Authenticates a student by email and password hash.
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body,
                                                     HttpSession session) {
        String email = trim(body.get("email")).toLowerCase();
        String password = body.get("password");

        if (email.isEmpty() || password == null || password.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Email and password are required."
            ));
        }

        try {
            Student student = studentDAO.findByEmail(email);
            if (student == null || !PasswordUtil.verifyPassword(password, student.getPasswordHash())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                        "error", "Invalid email or password."
                ));
            }

            storeSession(session, student);
            return ResponseEntity.ok(studentPayload(student));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Database error while logging in. Please check your MySQL connection."
            ));
        }
    }

    /**
     * Logs out the current student by invalidating the server session.
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Logged out successfully."));
    }

    /**
     * Returns the currently logged-in student's basic info, or 401 if not logged in.
     */
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> currentUser(HttpSession session) {
        Object studentId = session.getAttribute(SESSION_STUDENT_ID);
        if (studentId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not logged in."));
        }
        return ResponseEntity.ok(Map.of(
                "id", studentId,
                "name", session.getAttribute(SESSION_STUDENT_NAME),
                "email", session.getAttribute(SESSION_STUDENT_EMAIL)
        ));
    }

    private void storeSession(HttpSession session, Student student) {
        session.setAttribute(SESSION_STUDENT_ID, student.getId());
        session.setAttribute(SESSION_STUDENT_NAME, student.getName());
        session.setAttribute(SESSION_STUDENT_EMAIL, student.getEmail());
    }

    private Map<String, Object> studentPayload(Student student) {
        return Map.of(
                "id", student.getId(),
                "name", student.getName(),
                "email", student.getEmail()
        );
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}

package model;

import java.sql.Timestamp;

/**
 * User class representing restaurant staff members (Manager, Cashier, Staff) who can log in.
 * Demonstrates:
 * 1. Inheritance - Extends Person base class.
 * 2. Encapsulation - Private fields with validation in setters.
 * 3. Polymorphism - Overrides getRoleDescription() and toString().
 */
public class User extends Person {
    private String username;
    private String password;
    private String role; // e.g., MANAGER, CASHIER, STAFF
    private Timestamp createdAt;

    public User() {
        super();
        this.role = "STAFF";
    }

    public User(int id, String username, String password, String fullName, String role, String phone, String email) {
        super(id, fullName, phone, email);
        setUsername(username);
        setPassword(password);
        setRole(role);
    }

    public User(String username, String password, String fullName, String role) {
        this(0, username, password, fullName, role, "", "");
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be blank.");
        }
        this.username = username.trim();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = (role != null && !role.trim().isEmpty()) ? role.trim().toUpperCase() : "STAFF";
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String getRoleDescription() {
        return "Restaurant Staff (" + role + ")";
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", getName(), role);
    }
}

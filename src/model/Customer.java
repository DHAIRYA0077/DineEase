package model;

import java.sql.Timestamp;

/**
 * Customer class representing a restaurant guest.
 * Demonstrates:
 * 1. Inheritance - Extends Person base class.
 * 2. Polymorphism - Overrides getRoleDescription() and toString().
 */
public class Customer extends Person {
    private Timestamp createdAt;

    public Customer() {
        super();
    }

    public Customer(int id, String name, String phone, String email) {
        super(id, name, phone, email);
    }

    public Customer(String name, String phone, String email) {
        super(name, phone, email);
    }

    public Customer(int id, String name, String phone, String email, Timestamp createdAt) {
        super(id, name, phone, email);
        this.createdAt = createdAt;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String getRoleDescription() {
        return "Restaurant Dining Customer";
    }

    @Override
    public String toString() {
        return String.format("Customer #%d: %s | %s", getId(), getName(), getPhone());
    }
}

package model;

/**
 * Abstract class representing a generic Person in the system.
 * Demonstrates:
 * 1. Abstraction - Abstract base class defining common person attributes.
 * 2. Encapsulation - Private fields with public getters, setters, and validation.
 */
public abstract class Person {
    private int id;
    private String name;
    private String phone;
    private String email;

    public Person() {}

    public Person(int id, String name, String phone, String email) {
        this.id = id;
        setName(name);
        setPhone(phone);
        setEmail(email);
    }

    public Person(String name, String phone, String email) {
        this(0, name, phone, email);
    }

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
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Person name cannot be null or empty.");
        }
        this.name = name.trim();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone != null ? phone.trim() : "";
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim() : "";
    }

    /**
     * Abstract method to describe role-specific details.
     */
    public abstract String getRoleDescription();

    @Override
    public String toString() {
        return String.format("%s (Phone: %s)", name, phone);
    }
}

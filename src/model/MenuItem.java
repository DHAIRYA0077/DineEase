package model;

import java.sql.Timestamp;

/**
 * MenuItem represents an individual dish or beverage on the restaurant menu.
 * Demonstrates:
 * 1. Encapsulation - Private fields with price/name validation.
 * 2. Comparable Interface - Natural ordering by price for DSA sorting algorithms.
 */
public class MenuItem implements Comparable<MenuItem> {
    private int itemId;
    private String name;
    private String category;
    private double price;
    private String description;
    private boolean isAvailable;
    private Timestamp createdAt;

    public MenuItem() {
        this.isAvailable = true;
    }

    public MenuItem(int itemId, String name, String category, double price, String description, boolean isAvailable) {
        this.itemId = itemId;
        setName(name);
        setCategory(category);
        setPrice(price);
        this.description = description != null ? description.trim() : "";
        this.isAvailable = isAvailable;
    }

    public MenuItem(String name, String category, double price, String description, boolean isAvailable) {
        this(0, name, category, price, description, isAvailable);
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Menu item name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
        this.category = category.trim();
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Item price cannot be negative.");
        }
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description != null ? description.trim() : "";
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Natural comparison based on price (ascending order) for DSA sorting.
     */
    @Override
    public int compareTo(MenuItem other) {
        return Double.compare(this.price, other.price);
    }

    @Override
    public String toString() {
        return String.format("%s - ₹%.2f (%s)", name, price, category);
    }
}

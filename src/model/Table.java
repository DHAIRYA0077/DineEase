package model;

import java.sql.Timestamp;

/**
 * Table class representing a dining table in the restaurant.
 * Demonstrates:
 * 1. Encapsulation - Private fields with validation checks.
 * 2. Real-world state tracking (AVAILABLE vs OCCUPIED).
 */
public class Table {
    private int tableId;
    private String tableNumber;
    private int seatingCapacity;
    private TableStatus status;
    private String location;
    private Timestamp createdAt;

    public Table() {
        this.status = TableStatus.AVAILABLE;
        this.location = "Main Dining";
    }

    public Table(int tableId, String tableNumber, int seatingCapacity, TableStatus status, String location) {
        this.tableId = tableId;
        setTableNumber(tableNumber);
        setSeatingCapacity(seatingCapacity);
        this.status = status != null ? status : TableStatus.AVAILABLE;
        this.location = location != null ? location.trim() : "Main Dining";
    }

    public Table(String tableNumber, int seatingCapacity, String location) {
        this(0, tableNumber, seatingCapacity, TableStatus.AVAILABLE, location);
    }

    public int getTableId() {
        return tableId;
    }

    public void setTableId(int tableId) {
        this.tableId = tableId;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(String tableNumber) {
        if (tableNumber == null || tableNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Table number cannot be blank.");
        }
        this.tableNumber = tableNumber.trim();
    }

    public int getSeatingCapacity() {
        return seatingCapacity;
    }

    public void setSeatingCapacity(int seatingCapacity) {
        if (seatingCapacity <= 0) {
            throw new IllegalArgumentException("Seating capacity must be greater than zero.");
        }
        this.seatingCapacity = seatingCapacity;
    }

    public TableStatus getStatus() {
        return status;
    }

    public void setStatus(TableStatus status) {
        this.status = status != null ? status : TableStatus.AVAILABLE;
    }

    public boolean isAvailable() {
        return this.status == TableStatus.AVAILABLE;
    }

    public boolean isOccupied() {
        return this.status == TableStatus.OCCUPIED;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = (location != null && !location.trim().isEmpty()) ? location.trim() : "Main Dining";
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("%s (%d seats) [%s]", tableNumber, seatingCapacity, status);
    }
}

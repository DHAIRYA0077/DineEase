package model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Order class representing a customer dine-in order.
 * Demonstrates:
 * 1. Abstraction - Implements OrderOperations interface.
 * 2. DSA - Uses ArrayList to maintain dynamic list of OrderItem objects.
 * 3. Encapsulation - Manages internal items list and recalculates totals automatically.
 */
public class Order implements OrderOperations {
    private int orderId;
    private int tableId;
    private String tableNumber;
    private Integer customerId;
    private Customer customer;
    private OrderStatus orderStatus;
    private double totalAmount;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // DSA Requirement: ArrayList for dynamic order items collection
    private final List<OrderItem> items = new ArrayList<>();

    public Order() {
        this.orderStatus = OrderStatus.PENDING;
        this.totalAmount = 0.0;
    }

    public Order(int orderId, int tableId, Integer customerId, OrderStatus orderStatus, double totalAmount) {
        this.orderId = orderId;
        this.tableId = tableId;
        this.customerId = customerId;
        this.orderStatus = orderStatus != null ? orderStatus : OrderStatus.PENDING;
        this.totalAmount = totalAmount;
    }

    public Order(int tableId, Integer customerId) {
        this(0, tableId, customerId, OrderStatus.PENDING, 0.0);
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
        // propagate to existing items
        for (OrderItem item : items) {
            item.setOrderId(orderId);
        }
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
        this.tableNumber = tableNumber;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
        if (customer != null) {
            this.customerId = customer.getId();
        }
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus != null ? orderStatus : OrderStatus.PENDING;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void setItems(List<OrderItem> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        calculateTotal();
    }

    // ==========================================
    // OrderOperations Interface Implementation
    // ==========================================

    @Override
    public void addItem(OrderItem newItem) {
        if (newItem == null) return;

        // Check if item already exists in this order; if so, combine quantities
        boolean exists = false;
        for (OrderItem item : items) {
            if (item.getItemId() == newItem.getItemId()) {
                item.setQuantity(item.getQuantity() + newItem.getQuantity());
                exists = true;
                break;
            }
        }

        if (!exists) {
            newItem.setOrderId(this.orderId);
            items.add(newItem);
        }

        calculateTotal();
    }

    @Override
    public boolean removeItem(int itemId) {
        boolean removed = items.removeIf(item -> item.getItemId() == itemId);
        if (removed) {
            calculateTotal();
        }
        return removed;
    }

    @Override
    public boolean updateQuantity(int itemId, int quantity) {
        if (quantity <= 0) {
            return removeItem(itemId);
        }
        for (OrderItem item : items) {
            if (item.getItemId() == itemId) {
                item.setQuantity(quantity);
                calculateTotal();
                return true;
            }
        }
        return false;
    }

    @Override
    public double calculateTotal() {
        double sum = 0.0;
        for (OrderItem item : items) {
            sum += item.getSubtotal();
        }
        this.totalAmount = Math.round(sum * 100.0) / 100.0;
        return this.totalAmount;
    }

    @Override
    public String toString() {
        return String.format("Order #%d | Table: %s | Items: %d | Total: ₹%.2f [%s]",
                orderId, (tableNumber != null ? tableNumber : "ID:" + tableId), items.size(), totalAmount, orderStatus);
    }
}

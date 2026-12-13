package model;

/**
 * OrderItem represents a line item inside an Order.
 * Demonstrates:
 * 1. Encapsulation - Private fields with validation (quantity > 0, unitPrice >= 0).
 * 2. Automatic subtotal recalculation upon quantity change.
 */
public class OrderItem {
    private int orderItemId;
    private int orderId;
    private int itemId;
    private String itemName;
    private String category;
    private int quantity;
    private double unitPrice;
    private double subtotal;

    public OrderItem() {}

    public OrderItem(int orderItemId, int orderId, int itemId, String itemName, String category, int quantity, double unitPrice) {
        this.orderItemId = orderItemId;
        this.orderId = orderId;
        this.itemId = itemId;
        this.itemName = itemName;
        this.category = category;
        setQuantity(quantity);
        setUnitPrice(unitPrice);
        calculateSubtotal();
    }

    public OrderItem(int itemId, String itemName, String category, int quantity, double unitPrice) {
        this(0, 0, itemId, itemName, category, quantity, unitPrice);
    }

    public OrderItem(MenuItem menuItem, int quantity) {
        this(0, 0, menuItem.getItemId(), menuItem.getName(), menuItem.getCategory(), quantity, menuItem.getPrice());
    }

    public int getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(int orderItemId) {
        this.orderItemId = orderItemId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        this.quantity = quantity;
        calculateSubtotal();
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }
        this.unitPrice = unitPrice;
        calculateSubtotal();
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public void calculateSubtotal() {
        this.subtotal = this.quantity * this.unitPrice;
    }

    @Override
    public String toString() {
        return String.format("%s x %d = ₹%.2f", itemName, quantity, subtotal);
    }
}

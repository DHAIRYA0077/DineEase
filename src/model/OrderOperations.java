package model;

/**
 * Interface representing operations that can be performed on an Order.
 * Demonstrates: Abstraction - Contract for order lifecycle manipulation.
 */
public interface OrderOperations {
    void addItem(OrderItem item);
    boolean removeItem(int itemId);
    boolean updateQuantity(int itemId, int quantity);
    double calculateTotal();
}

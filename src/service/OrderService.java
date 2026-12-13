package service;

import dao.CustomerDAO;
import dao.OrderDAO;
import dao.TableDAO;
import model.*;
import utils.OrderActionStack;

import java.sql.SQLException;
import java.util.List;

/**
 * Service managing Customer Orders.
 * Demonstrates:
 * 1. DSA - Uses OrderActionStack (LIFO Stack) to support Undo operations on active orders.
 * 2. Order lifecycle management (PENDING -> PREPARING -> COMPLETED).
 */
public class OrderService {
    private final OrderDAO orderDAO;
    private final TableDAO tableDAO;
    private final CustomerDAO customerDAO;

    // DSA Requirement: Stack for undoing recent order modifications
    private final OrderActionStack actionStack = new OrderActionStack();

    public OrderService() {
        this.orderDAO = new OrderDAO();
        this.tableDAO = new TableDAO();
        this.customerDAO = new CustomerDAO();
    }

    public OrderService(OrderDAO orderDAO, TableDAO tableDAO, CustomerDAO customerDAO) {
        this.orderDAO = orderDAO;
        this.tableDAO = tableDAO;
        this.customerDAO = customerDAO;
    }

    public OrderActionStack getActionStack() {
        return actionStack;
    }

    /**
     * Creates and saves a new order for a table and optional customer.
     */
    public Order createOrder(int tableId, String customerName, String customerPhone, String customerEmail, List<OrderItem> items) throws SQLException {
        return createOrder(tableId, customerName, customerPhone, customerEmail, items, OrderStatus.PENDING);
    }

    /**
     * Creates and saves a new order with an explicit initial status.
     */
    public Order createOrder(int tableId, String customerName, String customerPhone, String customerEmail,
                             List<OrderItem> items, OrderStatus initialStatus) throws SQLException {
        // Find or create customer if name provided
        Customer customer = null;
        if (customerName != null && !customerName.trim().isEmpty()) {
            customer = customerDAO.findOrCreateCustomer(customerName.trim(), customerPhone, customerEmail);
        }

        Order order = new Order(tableId, customer != null ? customer.getId() : null);
        if (customer != null) {
            order.setCustomer(customer);
        }
        order.setOrderStatus(initialStatus != null ? initialStatus : OrderStatus.PENDING);
        if (items != null) {
            for (OrderItem it : items) {
                order.addItem(it);
            }
        }

        boolean saved = orderDAO.createOrder(order);
        if (!saved) {
            throw new SQLException("Failed to save order to database.");
        }

        // Clear undo stack for newly committed order
        actionStack.clear();
        return order;
    }

    /**
     * Adds an item to the current in-memory order and pushes an ADD action onto the undo stack.
     */
    public void addItemWithUndo(Order activeOrder, MenuItem menuItem, int quantity) {
        if (activeOrder == null || menuItem == null || quantity <= 0) return;

        // Check if item was already present to record correct old quantity
        int oldQty = 0;
        OrderItem targetItem = null;
        for (OrderItem it : activeOrder.getItems()) {
            if (it.getItemId() == menuItem.getItemId()) {
                oldQty = it.getQuantity();
                targetItem = it;
                break;
            }
        }

        OrderItem newItem = new OrderItem(menuItem, quantity);
        activeOrder.addItem(newItem);

        if (targetItem != null) {
            actionStack.recordQuantityChange(targetItem, oldQty, oldQty + quantity);
        } else {
            // Find newly added item in order
            for (OrderItem it : activeOrder.getItems()) {
                if (it.getItemId() == menuItem.getItemId()) {
                    actionStack.recordAdd(it);
                    break;
                }
            }
        }
    }

    /**
     * Removes an item from the current order and pushes a REMOVE action onto the undo stack.
     */
    public void removeItemWithUndo(Order activeOrder, int itemId) {
        if (activeOrder == null) return;
        OrderItem target = null;
        for (OrderItem it : activeOrder.getItems()) {
            if (it.getItemId() == itemId) {
                target = it;
                break;
            }
        }

        if (target != null) {
            actionStack.recordRemove(target);
            activeOrder.removeItem(itemId);
        }
    }

    /**
     * Updates item quantity and pushes a change action onto the undo stack.
     */
    public void updateQuantityWithUndo(Order activeOrder, int itemId, int newQuantity) {
        if (activeOrder == null) return;
        if (newQuantity <= 0) {
            removeItemWithUndo(activeOrder, itemId);
            return;
        }
        for (OrderItem it : activeOrder.getItems()) {
            if (it.getItemId() == itemId) {
                int oldQty = it.getQuantity();
                actionStack.recordQuantityChange(it, oldQty, newQuantity);
                activeOrder.updateQuantity(itemId, newQuantity);
                break;
            }
        }
    }

    /**
     * Reverses the most recent order action using the DSA Stack.
     * @return true if an action was popped and undone, false if stack was empty
     */
    public boolean undoLastAction(Order activeOrder) {
        if (activeOrder == null || !actionStack.hasActions()) {
            return false;
        }

        OrderActionStack.OrderAction last = actionStack.popLastAction();
        if (last == null) return false;

        switch (last.getType()) {
            case ADD:
                // Was added -> remove it or restore previous quantity
                if (last.getPreviousQuantity() == 0) {
                    activeOrder.removeItem(last.getItem().getItemId());
                } else {
                    activeOrder.updateQuantity(last.getItem().getItemId(), last.getPreviousQuantity());
                }
                break;

            case REMOVE:
                // Was removed -> re-add with previous quantity
                activeOrder.addItem(new OrderItem(
                        last.getItem().getItemId(),
                        last.getItem().getItemName(),
                        last.getItem().getCategory(),
                        last.getPreviousQuantity(),
                        last.getItem().getUnitPrice()
                ));
                break;

            case UPDATE_QTY:
                // Revert to old quantity
                if (!activeOrder.updateQuantity(last.getItem().getItemId(), last.getPreviousQuantity())
                        && last.getPreviousQuantity() > 0) {
                    activeOrder.addItem(new OrderItem(
                            last.getItem().getItemId(),
                            last.getItem().getItemName(),
                            last.getItem().getCategory(),
                            last.getPreviousQuantity(),
                            last.getItem().getUnitPrice()
                    ));
                }
                break;
        }

        return true;
    }

    public boolean updateOrderItemsInDB(int orderId, List<OrderItem> items, double total) throws SQLException {
        return orderDAO.updateOrderItems(orderId, items, total);
    }

    public boolean updateOrderStatus(int orderId, OrderStatus status) throws SQLException {
        return orderDAO.updateOrderStatus(orderId, status);
    }

    public Order getOrderById(int orderId) throws SQLException {
        return orderDAO.getOrderById(orderId);
    }

    public Order getActiveOrderByTableId(int tableId) throws SQLException {
        return orderDAO.getActiveOrderByTableId(tableId);
    }

    public List<Order> getAllOrders() throws SQLException {
        return orderDAO.getAllOrders();
    }

    public List<Order> getActiveOrders() throws SQLException {
        return orderDAO.getActiveOrders();
    }

    public int getActiveOrdersCount() throws SQLException {
        return orderDAO.countActiveOrders();
    }
}

package dao;

import database.DatabaseConnection;
import model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for Order and OrderItem entities.
 * Implements transaction management for saving orders and child order items.
 */
public class OrderDAO {

    public boolean createOrder(Order order) throws SQLException {
        String insertOrderSql = "INSERT INTO orders (table_id, customer_id, order_status, total_amount) VALUES (?, ?, ?, ?)";
        String insertItemSql = "INSERT INTO order_items (order_id, item_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Begin transaction

            try (PreparedStatement psOrder = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                psOrder.setInt(1, order.getTableId());
                if (order.getCustomerId() != null) {
                    psOrder.setInt(2, order.getCustomerId());
                } else {
                    psOrder.setNull(2, Types.INTEGER);
                }
                psOrder.setString(3, order.getOrderStatus().name());
                psOrder.setDouble(4, order.getTotalAmount());

                psOrder.executeUpdate();
                try (ResultSet rs = psOrder.getGeneratedKeys()) {
                    if (rs.next()) {
                        order.setOrderId(rs.getInt(1));
                    }
                }
            }

            // Insert child line items
            if (!order.getItems().isEmpty()) {
                try (PreparedStatement psItem = conn.prepareStatement(insertItemSql, Statement.RETURN_GENERATED_KEYS)) {
                    for (OrderItem item : order.getItems()) {
                        psItem.setInt(1, order.getOrderId());
                        psItem.setInt(2, item.getItemId());
                        psItem.setInt(3, item.getQuantity());
                        psItem.setDouble(4, item.getUnitPrice());
                        psItem.setDouble(5, item.getSubtotal());
                        psItem.addBatch();
                    }
                    psItem.executeBatch();
                }
            }

            // Update table status to OCCUPIED
            String updateTableSql = "UPDATE restaurant_tables SET status = 'OCCUPIED' WHERE table_id = ?";
            try (PreparedStatement psTable = conn.prepareStatement(updateTableSql)) {
                psTable.setInt(1, order.getTableId());
                psTable.executeUpdate();
            }

            conn.commit(); // Transaction successful
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on failure
                } catch (SQLException ex) {
                    System.err.println("Rollback error in createOrder: " + ex.getMessage());
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean updateOrderItems(int orderId, List<OrderItem> items, double newTotal) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Begin transaction

            // Delete previous items
            String deleteSql = "DELETE FROM order_items WHERE order_id = ?";
            try (PreparedStatement psDel = conn.prepareStatement(deleteSql)) {
                psDel.setInt(1, orderId);
                psDel.executeUpdate();
            }

            // Insert current items
            if (items != null && !items.isEmpty()) {
                String insertItemSql = "INSERT INTO order_items (order_id, item_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement psItem = conn.prepareStatement(insertItemSql)) {
                    for (OrderItem item : items) {
                        psItem.setInt(1, orderId);
                        psItem.setInt(2, item.getItemId());
                        psItem.setInt(3, item.getQuantity());
                        psItem.setDouble(4, item.getUnitPrice());
                        psItem.setDouble(5, item.getSubtotal());
                        psItem.addBatch();
                    }
                    psItem.executeBatch();
                }
            }

            // Update order total amount
            String updateOrderSql = "UPDATE orders SET total_amount = ? WHERE order_id = ?";
            try (PreparedStatement psOrder = conn.prepareStatement(updateOrderSql)) {
                psOrder.setDouble(1, newTotal);
                psOrder.setInt(2, orderId);
                psOrder.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean updateOrderStatus(int orderId, OrderStatus status) throws SQLException {
        String sql = "UPDATE orders SET order_status = ? WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    public Order getOrderById(int orderId) throws SQLException {
        String sql = "SELECT o.*, t.table_number, c.name AS customer_name, c.phone AS customer_phone " +
                "FROM orders o " +
                "JOIN restaurant_tables t ON o.table_id = t.table_id " +
                "LEFT JOIN customers c ON o.customer_id = c.customer_id " +
                "WHERE o.order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order order = mapRowToOrder(rs);
                    order.setItems(getOrderItems(orderId));
                    return order;
                }
            }
        }
        return null;
    }

    public Order getActiveOrderByTableId(int tableId) throws SQLException {
        String sql = "SELECT o.*, t.table_number, c.name AS customer_name, c.phone AS customer_phone " +
                "FROM orders o " +
                "JOIN restaurant_tables t ON o.table_id = t.table_id " +
                "LEFT JOIN customers c ON o.customer_id = c.customer_id " +
                "WHERE o.table_id = ? AND o.order_status IN ('PENDING', 'PREPARING') " +
                "ORDER BY o.order_id DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tableId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order order = mapRowToOrder(rs);
                    order.setItems(getOrderItems(order.getOrderId()));
                    return order;
                }
            }
        }
        return null;
    }

    public List<OrderItem> getOrderItems(int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.*, m.name AS item_name, m.category " +
                "FROM order_items oi " +
                "JOIN menu_items m ON oi.item_id = m.item_id " +
                "WHERE oi.order_id = ? ORDER BY oi.order_item_id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setOrderItemId(rs.getInt("order_item_id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setItemId(rs.getInt("item_id"));
                    item.setItemName(rs.getString("item_name"));
                    item.setCategory(rs.getString("category"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getDouble("unit_price"));
                    item.setSubtotal(rs.getDouble("subtotal"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    public List<Order> getAllOrders() throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, t.table_number, c.name AS customer_name, c.phone AS customer_phone " +
                "FROM orders o " +
                "JOIN restaurant_tables t ON o.table_id = t.table_id " +
                "LEFT JOIN customers c ON o.customer_id = c.customer_id " +
                "ORDER BY o.order_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Order o = mapRowToOrder(rs);
                o.setItems(getOrderItems(o.getOrderId()));
                list.add(o);
            }
        }
        return list;
    }

    public List<Order> getActiveOrders() throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, t.table_number, c.name AS customer_name, c.phone AS customer_phone " +
                "FROM orders o " +
                "JOIN restaurant_tables t ON o.table_id = t.table_id " +
                "LEFT JOIN customers c ON o.customer_id = c.customer_id " +
                "WHERE o.order_status IN ('PENDING', 'PREPARING') " +
                "ORDER BY o.order_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Order o = mapRowToOrder(rs);
                o.setItems(getOrderItems(o.getOrderId()));
                list.add(o);
            }
        }
        return list;
    }

    public int countActiveOrders() throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders WHERE order_status IN ('PENDING', 'PREPARING')";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Order mapRowToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getInt("order_id"));
        order.setTableId(rs.getInt("table_id"));
        order.setTableNumber(rs.getString("table_number"));

        int custId = rs.getInt("customer_id");
        if (!rs.wasNull()) {
            order.setCustomerId(custId);
            Customer c = new Customer();
            c.setId(custId);
            c.setName(rs.getString("customer_name"));
            c.setPhone(rs.getString("customer_phone"));
            order.setCustomer(c);
        }

        order.setOrderStatus(OrderStatus.fromString(rs.getString("order_status")));
        order.setTotalAmount(rs.getDouble("total_amount"));
        order.setCreatedAt(rs.getTimestamp("created_at"));
        order.setUpdatedAt(rs.getTimestamp("updated_at"));
        return order;
    }
}

package dao;

import database.DatabaseConnection;
import model.Payment;
import model.PaymentMethod;
import model.PaymentStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for Payment records.
 * Demonstrates:
 * 1. Transaction-safe ACID processing with commit() and rollback().
 * 2. Guaranteed consistency: Bill marked PAID, Order marked COMPLETED,
 *    and Table released to AVAILABLE in a single atomic transaction.
 */
public class PaymentDAO {

    /**
     * Executes transaction-safe payment confirmation.
     * Atomically:
     *  1. Inserts payment record.
     *  2. Updates Bill status to PAID.
     *  3. Updates Order status to COMPLETED.
     *  4. Releases Table status to AVAILABLE.
     * If ANY step fails, rolls back completely.
     */
    public boolean processPaymentTransaction(Payment payment, int orderId, int tableId) throws SQLException {
        String insertPaymentSql = "INSERT INTO payments (bill_id, payment_method, amount_paid, payment_status, transaction_reference) " +
                "VALUES (?, ?, ?, ?, ?)";
        String updateBillSql = "UPDATE bills SET bill_status = 'PAID' WHERE bill_id = ?";
        String updateOrderSql = "UPDATE orders SET order_status = 'COMPLETED' WHERE order_id = ?";
        String updateTableSql = "UPDATE restaurant_tables SET status = 'AVAILABLE' WHERE table_id = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Begin ACID transaction

            // Step 1: Insert Payment Record
            try (PreparedStatement psPay = conn.prepareStatement(insertPaymentSql, Statement.RETURN_GENERATED_KEYS)) {
                psPay.setInt(1, payment.getBillId());
                psPay.setString(2, payment.getPaymentMethod().name());
                psPay.setDouble(3, payment.getAmountPaid());
                psPay.setString(4, PaymentStatus.PAID.name());
                psPay.setString(5, payment.getTransactionReference());
                psPay.executeUpdate();

                try (ResultSet rs = psPay.getGeneratedKeys()) {
                    if (rs.next()) {
                        payment.setPaymentId(rs.getInt(1));
                    }
                }
            }

            // Step 2: Mark Bill as PAID
            try (PreparedStatement psBill = conn.prepareStatement(updateBillSql)) {
                psBill.setInt(1, payment.getBillId());
                int rows = psBill.executeUpdate();
                if (rows == 0) {
                    throw new SQLException("Bill ID " + payment.getBillId() + " not found or cannot be updated.");
                }
            }

            // Step 3: Mark Order as COMPLETED
            try (PreparedStatement psOrder = conn.prepareStatement(updateOrderSql)) {
                psOrder.setInt(1, orderId);
                psOrder.executeUpdate();
            }

            // Step 4: Release Table to AVAILABLE
            try (PreparedStatement psTable = conn.prepareStatement(updateTableSql)) {
                psTable.setInt(1, tableId);
                psTable.executeUpdate();
            }

            // All steps succeeded -> commit
            conn.commit();
            return true;
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    System.err.println("Payment transaction failed. Rolling back changes... Reason: " + ex.getMessage());
                    conn.rollback();
                } catch (SQLException rbEx) {
                    System.err.println("Rollback error: " + rbEx.getMessage());
                }
            }
            throw ex;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Payment> getAllPayments() throws SQLException {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT p.*, b.bill_number FROM payments p " +
                "JOIN bills b ON p.bill_id = b.bill_id " +
                "ORDER BY p.payment_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowToPayment(rs));
            }
        }
        return list;
    }

    public List<Payment> getPaymentsByBillId(int billId) throws SQLException {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT p.*, b.bill_number FROM payments p " +
                "JOIN bills b ON p.bill_id = b.bill_id " +
                "WHERE p.bill_id = ? ORDER BY p.payment_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, billId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToPayment(rs));
                }
            }
        }
        return list;
    }

    private Payment mapRowToPayment(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setPaymentId(rs.getInt("payment_id"));
        p.setBillId(rs.getInt("bill_id"));
        p.setBillNumber(rs.getString("bill_number"));
        p.setPaymentMethod(PaymentMethod.fromString(rs.getString("payment_method")));
        p.setAmountPaid(rs.getDouble("amount_paid"));
        p.setPaymentStatus(PaymentStatus.fromString(rs.getString("payment_status")));
        p.setTransactionReference(rs.getString("transaction_reference"));
        p.setPaymentDate(rs.getTimestamp("payment_date"));
        return p;
    }
}

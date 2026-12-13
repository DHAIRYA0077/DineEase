package dao;

import database.DatabaseConnection;
import model.Bill;
import model.BillStatus;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Data Access Object (DAO) for Bill records.
 * Handles bill generation, calculations persistence, and revenue tracking.
 */
public class BillDAO {

    public boolean createBill(Bill bill) throws SQLException {
        String sql = "INSERT INTO bills (bill_number, order_id, subtotal, tax_percentage, tax_amount, " +
                "discount_type, discount_amount, final_amount, bill_status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, bill.getBillNumber());
            ps.setInt(2, bill.getOrderId());
            ps.setDouble(3, bill.getSubtotal());
            ps.setDouble(4, bill.getTaxPercentage());
            ps.setDouble(5, bill.getTaxAmount());
            ps.setString(6, bill.getDiscountType());
            ps.setDouble(7, bill.getDiscountAmount());
            ps.setDouble(8, bill.getFinalAmount());
            ps.setString(9, bill.getBillStatus().name());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        bill.setBillId(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean updateBill(Bill bill) throws SQLException {
        String sql = "UPDATE bills SET subtotal = ?, tax_percentage = ?, tax_amount = ?, " +
                "discount_type = ?, discount_amount = ?, final_amount = ?, bill_status = ? WHERE bill_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, bill.getSubtotal());
            ps.setDouble(2, bill.getTaxPercentage());
            ps.setDouble(3, bill.getTaxAmount());
            ps.setString(4, bill.getDiscountType());
            ps.setDouble(5, bill.getDiscountAmount());
            ps.setDouble(6, bill.getFinalAmount());
            ps.setString(7, bill.getBillStatus().name());
            ps.setInt(8, bill.getBillId());
            return ps.executeUpdate() > 0;
        }
    }

    public Bill getBillById(int billId) throws SQLException {
        String sql = "SELECT * FROM bills WHERE bill_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, billId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBill(rs);
                }
            }
        }
        return null;
    }

    public Bill getBillByOrderId(int orderId) throws SQLException {
        String sql = "SELECT * FROM bills WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBill(rs);
                }
            }
        }
        return null;
    }

    public Bill getBillByNumber(String billNumber) throws SQLException {
        String sql = "SELECT * FROM bills WHERE bill_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, billNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBill(rs);
                }
            }
        }
        return null;
    }

    public boolean updateBillStatus(int billId, BillStatus status) throws SQLException {
        String sql = "UPDATE bills SET bill_status = ? WHERE bill_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, billId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Bill> getAllBills() throws SQLException {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT * FROM bills ORDER BY bill_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowToBill(rs));
            }
        }
        return list;
    }

    /**
     * Calculates sum of all PAID bills created today.
     */
    public double getTodayTotalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(final_amount), 0.0) FROM bills " +
                "WHERE bill_status = 'PAID' AND DATE(bill_date) = CURDATE()";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0.0;
    }

    /**
     * Generates a unique, chronological bill number: BILL-YYYYMMDD-XXXX
     */
    public String generateNextBillNumber() throws SQLException {
        String datePrefix = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String prefix = "BILL-" + datePrefix + "-";
        String sql = "SELECT bill_number FROM bills WHERE bill_number LIKE ? ORDER BY bill_number DESC LIMIT 1";
        int sequence = 1;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String lastBill = rs.getString(1);
                    if (lastBill != null && lastBill.startsWith(prefix)) {
                        try {
                            sequence = Integer.parseInt(lastBill.substring(prefix.length())) + 1;
                        } catch (NumberFormatException ignored) {
                            sequence = 1;
                        }
                    }
                }
            }
        }
        return String.format("%s%04d", prefix, sequence);
    }

    private Bill mapRowToBill(ResultSet rs) throws SQLException {
        Bill b = new Bill();
        b.setBillId(rs.getInt("bill_id"));
        b.setBillNumber(rs.getString("bill_number"));
        b.setOrderId(rs.getInt("order_id"));
        b.setSubtotal(rs.getDouble("subtotal"));
        b.setTaxPercentage(rs.getDouble("tax_percentage"));
        b.setTaxAmount(rs.getDouble("tax_amount"));
        b.setDiscountType(rs.getString("discount_type"));
        b.setDiscountAmount(rs.getDouble("discount_amount"));
        b.setFinalAmount(rs.getDouble("final_amount"));
        b.setBillStatus(BillStatus.fromString(rs.getString("bill_status")));
        b.setBillDate(rs.getTimestamp("bill_date"));
        return b;
    }
}

package dao;

import database.DatabaseConnection;
import model.Table;
import model.TableStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for Table entities.
 * Implements CRUD operations, table status tracking, and allocation queries.
 */
public class TableDAO {

    public boolean addTable(Table table) throws SQLException {
        String sql = "INSERT INTO restaurant_tables (table_number, seating_capacity, status, location) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, table.getTableNumber());
            ps.setInt(2, table.getSeatingCapacity());
            ps.setString(3, table.getStatus().name());
            ps.setString(4, table.getLocation());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        table.setTableId(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean updateTable(Table table) throws SQLException {
        String sql = "UPDATE restaurant_tables SET table_number = ?, seating_capacity = ?, location = ? WHERE table_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, table.getTableNumber());
            ps.setInt(2, table.getSeatingCapacity());
            ps.setString(3, table.getLocation());
            ps.setInt(4, table.getTableId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateTableStatus(int tableId, TableStatus status) throws SQLException {
        String sql = "UPDATE restaurant_tables SET status = ? WHERE table_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, tableId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteTable(int tableId) throws SQLException {
        String sql = "DELETE FROM restaurant_tables WHERE table_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tableId);
            return ps.executeUpdate() > 0;
        }
    }

    public Table getTableById(int tableId) throws SQLException {
        String sql = "SELECT * FROM restaurant_tables WHERE table_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tableId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToTable(rs);
                }
            }
        }
        return null;
    }

    public Table getTableByNumber(String tableNumber) throws SQLException {
        String sql = "SELECT * FROM restaurant_tables WHERE table_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tableNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToTable(rs);
                }
            }
        }
        return null;
    }

    public List<Table> getAllTables() throws SQLException {
        List<Table> list = new ArrayList<>();
        String sql = "SELECT * FROM restaurant_tables ORDER BY table_id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowToTable(rs));
            }
        }
        return list;
    }

    public List<Table> getAvailableTables() throws SQLException {
        List<Table> list = new ArrayList<>();
        String sql = "SELECT * FROM restaurant_tables WHERE status = 'AVAILABLE' ORDER BY table_id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowToTable(rs));
            }
        }
        return list;
    }

    public int countTotalTables() throws SQLException {
        String sql = "SELECT COUNT(*) FROM restaurant_tables";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    public int countAvailableTables() throws SQLException {
        String sql = "SELECT COUNT(*) FROM restaurant_tables WHERE status = 'AVAILABLE'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    public int countOccupiedTables() throws SQLException {
        String sql = "SELECT COUNT(*) FROM restaurant_tables WHERE status = 'OCCUPIED'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Table mapRowToTable(ResultSet rs) throws SQLException {
        Table table = new Table();
        table.setTableId(rs.getInt("table_id"));
        table.setTableNumber(rs.getString("table_number"));
        table.setSeatingCapacity(rs.getInt("seating_capacity"));
        table.setStatus(TableStatus.fromString(rs.getString("status")));
        table.setLocation(rs.getString("location"));
        table.setCreatedAt(rs.getTimestamp("created_at"));
        return table;
    }
}

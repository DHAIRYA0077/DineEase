package dao;

import database.DatabaseConnection;
import model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for Staff User authentication and management.
 * Uses PreparedStatement to prevent SQL injection.
 */
public class UserDAO {

    /**
     * Ensures the users table exists in an existing database without disturbing existing data.
     */
    public void ensureUsersTableExists() throws SQLException {
        String createTableSql = "CREATE TABLE IF NOT EXISTS users (" +
                "user_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(50) NOT NULL UNIQUE, " +
                "password VARCHAR(100) NOT NULL, " +
                "full_name VARCHAR(100) NOT NULL, " +
                "role ENUM('MANAGER', 'CASHIER', 'STAFF') DEFAULT 'STAFF', " +
                "phone VARCHAR(20), " +
                "email VARCHAR(100), " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        String seedUsersSql = "INSERT IGNORE INTO users (username, password, full_name, role, phone, email) VALUES " +
                "('admin', 'admin123', 'Restaurant Manager', 'MANAGER', '9876543210', 'admin@dineease.com'), " +
                "('cashier', 'cashier123', 'Front Desk Cashier', 'CASHIER', '9876543211', 'cashier@dineease.com'), " +
                "('staff', 'staff123', 'Dining Floor Staff', 'STAFF', '9876543212', 'staff@dineease.com')";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(createTableSql);
            stmt.executeUpdate(seedUsersSql);
        }
    }

    /**
     * Authenticates a user by username and password using PreparedStatement.
     * Verifies password case-sensitively in Java for consistency across collations.
     */
    public User authenticate(String username, String password) throws SQLException {
        User user = getUserByUsername(username);
        if (user != null && user.getPassword() != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public boolean addUser(User user) throws SQLException {
        ensureUsersTableExists();
        String sql = "INSERT INTO users (username, password, full_name, role, phone, email) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getName());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getEmail());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public User getUserByUsername(String username) throws SQLException {
        ensureUsersTableExists();
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
            }
        }
        return null;
    }

    public List<User> getAllUsers() throws SQLException {
        ensureUsersTableExists();
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY user_id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowToUser(rs));
            }
        }
        return list;
    }

    private User mapRowToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setName(rs.getString("full_name"));
        user.setRole(rs.getString("role"));
        user.setPhone(rs.getString("phone"));
        user.setEmail(rs.getString("email"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }
}

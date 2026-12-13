package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages JDBC connections to MySQL database.
 * Demonstrates:
 * 1. Singleton Design Pattern for connection access.
 * 2. Proper error handling and diagnostic reporting.
 */
public class DatabaseConnection {
    private static Connection connection = null;

    // Load MySQL JDBC driver once
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("CRITICAL: MySQL JDBC Driver not found in classpath!");
            e.printStackTrace();
        }
    }

    private DatabaseConnection() {}

    /**
     * Opens and returns a MySQL connection for the caller's try-with-resources scope.
     * Creating a dedicated connection per DAO scope prevents nested calls or
     * concurrent threads from closing a shared connection mid-transaction.
     */
    public static Connection getConnection() throws SQLException {
        try {
            connection = DriverManager.getConnection(
                    DatabaseConfig.getJdbcUrl(),
                    DatabaseConfig.getUsername(),
                    DatabaseConfig.getPassword()
            );
            return connection;
        } catch (SQLException ex) {
            System.err.println("Database connection failed: " + ex.getMessage());
            throw ex;
        }
    }

    /**
     * Diagnostic method to test connectivity using current saved config.
     */
    public static boolean testConnection(StringBuilder messageBuffer) {
        return testConnection(
                DatabaseConfig.getHost(),
                DatabaseConfig.getPort(),
                DatabaseConfig.getDbName(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword(),
                messageBuffer
        );
    }

    /**
     * Diagnostic method to test connectivity with explicit credentials without mutating saved config.
     */
    public static boolean testConnection(String host, String port, String dbName,
                                         String username, String password, StringBuilder messageBuffer) {
        String url = DatabaseConfig.buildJdbcUrl(host, port, dbName);
        try (Connection testConn = DriverManager.getConnection(url, username, password)) {
            if (testConn != null && !testConn.isClosed()) {
                if (messageBuffer != null) {
                    messageBuffer.append("Successfully connected to MySQL database: ")
                            .append(dbName);
                }
                return true;
            }
        } catch (SQLException e) {
            if (messageBuffer != null) {
                messageBuffer.append("Connection Failed: ").append(e.getMessage());
            }
        }
        return false;
    }

    /**
     * Safely closes the shared connection if open.
     */
    public static synchronized void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            } finally {
                connection = null;
            }
        }
    }
}

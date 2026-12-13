package database;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Handles database configuration loading and persisting.
 * Allows easy switching of MySQL credentials (e.g. root/root or root/empty password).
 */
public class DatabaseConfig {
    private static final String CONFIG_FILE = "db_config.properties";

    private static String host = "localhost";
    private static String port = "3306";
    private static String dbName = "restaurant_db";
    private static String username = "root";
    private static String password = "mysql_77@"; // Common default for local MySQL

    static {
        loadConfig();
    }

    public static void loadConfig() {
        File file = new File(CONFIG_FILE);
        if (file.exists()) {
            Properties props = new Properties();
            try (FileInputStream fis = new FileInputStream(file)) {
                props.load(fis);
                host = props.getProperty("db.host", host);
                port = props.getProperty("db.port", port);
                dbName = props.getProperty("db.name", dbName);
                username = props.getProperty("db.user", username);
                password = props.getProperty("db.password", password);
            } catch (IOException e) {
                System.err.println("Could not load " + CONFIG_FILE + ", using defaults: " + e.getMessage());
            }
        } else {
            saveConfig();
        }
    }

    public static void saveConfig() {
        Properties props = new Properties();
        props.setProperty("db.host", host);
        props.setProperty("db.port", port);
        props.setProperty("db.name", dbName);
        props.setProperty("db.user", username);
        props.setProperty("db.password", password);

        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            props.store(fos, "Restaurant Management System Database Configuration");
        } catch (IOException e) {
            System.err.println("Could not save " + CONFIG_FILE + ": " + e.getMessage());
        }
    }

    public static String getJdbcUrl() {
        return buildJdbcUrl(host, port, dbName);
    }

    public static String buildJdbcUrl(String targetHost, String targetPort, String targetDbName) {
        return String.format("jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                targetHost, targetPort, targetDbName);
    }

    public static String getHost() { return host; }
    public static void setHost(String newHost) { host = newHost; }

    public static String getPort() { return port; }
    public static void setPort(String newPort) { port = newPort; }

    public static String getDbName() { return dbName; }
    public static void setDbName(String newDbName) { dbName = newDbName; }

    public static String getUsername() { return username; }
    public static void setUsername(String newUsername) { username = newUsername; }

    public static String getPassword() { return password; }
    public static void setPassword(String newPassword) { password = newPassword; }
}

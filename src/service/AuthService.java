package service;

import dao.UserDAO;
import model.User;
import utils.ValidationUtils;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Service handling staff login, authentication, and active session state.
 * Uses UserDAO (MySQL/JDBC) when database is connected, and provides a safe
 * in-memory fallback for default accounts if MySQL is not yet configured.
 */
public class AuthService {
    private final UserDAO userDAO;
    private final Map<String, User> fallbackUsers = new HashMap<>();
    private User currentUser;
    private boolean lastLoginUsedFallback = false;

    public AuthService() {
        this.userDAO = new UserDAO();
        initFallbackUsers();
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
        initFallbackUsers();
    }

    private void initFallbackUsers() {
        fallbackUsers.put("admin", new User(1, "admin", "admin123", "Restaurant Manager", "MANAGER", "9876543210", "admin@dineease.com"));
        fallbackUsers.put("cashier", new User(2, "cashier", "cashier123", "Front Desk Cashier", "CASHIER", "9876543211", "cashier@dineease.com"));
        fallbackUsers.put("staff", new User(3, "staff", "staff123", "Dining Floor Staff", "STAFF", "9876543212", "staff@dineease.com"));
    }

    /**
     * Authenticates user credentials.
     * Validates non-empty username/password first.
     */
    public User login(String username, String password) {
        if (!ValidationUtils.isNotEmpty(username)) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        String cleanUser = username.trim();
        lastLoginUsedFallback = false;

        if (userDAO != null) {
            try {
                User dbUser = userDAO.authenticate(cleanUser, password);
                if (dbUser != null) {
                    this.currentUser = dbUser;
                }
                return dbUser;
            } catch (SQLException e) {
                // Database unreachable: check built-in default accounts so staff can still open Database Settings
                lastLoginUsedFallback = true;
                User fallback = fallbackUsers.get(cleanUser.toLowerCase());
                if (fallback != null && fallback.getPassword().equals(password)) {
                    this.currentUser = fallback;
                    return fallback;
                }
                return null;
            }
        } else {
            User fallback = fallbackUsers.get(cleanUser.toLowerCase());
            if (fallback != null && fallback.getPassword().equals(password)) {
                this.currentUser = fallback;
                return fallback;
            }
            return null;
        }
    }

    /**
     * Registers a new user account so staff/users outside the 3 default accounts
     * can access the application and log in.
     * Saves to MySQL via UserDAO when reachable, and caches in memory for offline mode.
     */
    public User register(String username, String password, String fullName, String role, String phone, String email) {
        if (!ValidationUtils.isNotEmpty(fullName)) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        if (!ValidationUtils.isNotEmpty(username)) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        String cleanUser = username.trim();
        if (cleanUser.length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters.");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        if (!ValidationUtils.isValidPhone(phone)) {
            throw new IllegalArgumentException("Please enter a valid phone number (7-15 digits) or leave it blank.");
        }
        if (!ValidationUtils.isValidEmail(email)) {
            throw new IllegalArgumentException("Please enter a valid email address or leave it blank.");
        }

        String normalizedRole = (role != null && !role.trim().isEmpty()) ? role.trim().toUpperCase() : "STAFF";
        if (!"MANAGER".equals(normalizedRole) && !"CASHIER".equals(normalizedRole) && !"STAFF".equals(normalizedRole)) {
            throw new IllegalArgumentException("Role must be MANAGER, CASHIER, or STAFF.");
        }

        User newUser = new User(0, cleanUser, password, fullName.trim(), normalizedRole, phone, email);
        lastLoginUsedFallback = false;

        if (userDAO != null) {
            try {
                if (userDAO.getUserByUsername(cleanUser) != null) {
                    throw new IllegalArgumentException("Username '" + cleanUser + "' is already taken.");
                }
                boolean added = userDAO.addUser(newUser);
                if (!added) {
                    throw new IllegalStateException("Failed to create user account.");
                }
                fallbackUsers.put(cleanUser.toLowerCase(), newUser);
                this.currentUser = newUser;
                return newUser;
            } catch (SQLException e) {
                // Database unreachable: allow session registration in fallbackUsers
                lastLoginUsedFallback = true;
                if (fallbackUsers.containsKey(cleanUser.toLowerCase())) {
                    throw new IllegalArgumentException("Username '" + cleanUser + "' is already taken.");
                }
                newUser.setId(fallbackUsers.size() + 1);
                fallbackUsers.put(cleanUser.toLowerCase(), newUser);
                this.currentUser = newUser;
                return newUser;
            }
        } else {
            if (fallbackUsers.containsKey(cleanUser.toLowerCase())) {
                throw new IllegalArgumentException("Username '" + cleanUser + "' is already taken.");
            }
            newUser.setId(fallbackUsers.size() + 1);
            fallbackUsers.put(cleanUser.toLowerCase(), newUser);
            this.currentUser = newUser;
            return newUser;
        }
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean wasOfflineFallbackUsed() {
        return lastLoginUsedFallback;
    }
}

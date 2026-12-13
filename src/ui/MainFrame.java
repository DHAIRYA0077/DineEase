package ui;

import database.DatabaseConfig;
import database.DatabaseConnection;
import model.User;
import service.AuthService;
import service.BillingService;
import service.MenuService;
import service.OrderService;
import service.TableService;
import utils.AppConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Main Application Window.
 * Houses:
 * 1. Dark navy sidebar navigation with restaurant branding.
 * 2. CardLayout container managing all 6 primary modules.
 * 3. Database configuration modal for easily setting MySQL credentials.
 */
public class MainFrame extends JFrame {
    public static final String SCREEN_DASHBOARD = "DASHBOARD";
    public static final String SCREEN_TABLES = "TABLES";
    public static final String SCREEN_MENU = "MENU";
    public static final String SCREEN_ORDERS = "ORDERS";
    public static final String SCREEN_BILLING = "BILLING";
    public static final String SCREEN_PAYMENTS = "PAYMENTS";

    private final TableService tableService;
    private final MenuService menuService;
    private final OrderService orderService;
    private final BillingService billingService;
    private final AuthService authService;

    private CardLayout cardLayout;
    private JPanel cardsPanel;
    private final Map<String, JButton> navButtons = new HashMap<>();

    private DashboardPanel dashboardPanel;
    private TableManagementPanel tablePanel;
    private MenuManagementPanel menuPanel;
    private OrderManagementPanel orderPanel;
    private BillingPanel billingPanel;
    private PaymentHistoryPanel paymentsPanel;

    private JLabel statusLabel;
    private JLabel userSessionLabel;
    private JButton sidebarLoginBtn;

    public MainFrame() {
        super(AppConstants.APP_TITLE);

        // Initialize Services
        this.tableService = new TableService();
        this.menuService = new MenuService();
        this.orderService = new OrderService();
        this.billingService = new BillingService();
        this.authService = new AuthService();

        initWindow();
        initNavigation();
        initScreens();

        // Show Dashboard card without triggering DB error dialogs before connection check completes
        showScreen(SCREEN_DASHBOARD);
        updateAuthUI();
    }

    private void initWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1320, 840);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppConstants.COLOR_BACKGROUND);
    }

    private void initNavigation() {
        // Dark Navy Sidebar
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBackground(AppConstants.COLOR_SIDEBAR);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(30, 41, 59)));

        // Sidebar Brand Header
        JPanel brandBox = new JPanel(new GridLayout(2, 1, 0, 4));
        brandBox.setBackground(AppConstants.COLOR_SIDEBAR);
        brandBox.setBorder(new EmptyBorder(25, 20, 25, 20));

        JLabel brandName = new JLabel("DINEEASE");
        brandName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brandName.setForeground(Color.WHITE);

        JLabel brandSub = new JLabel("Restaurant Management System");
        brandSub.setFont(AppConstants.FONT_SMALL);
        brandSub.setForeground(new Color(148, 163, 184));

        brandBox.add(brandName);
        brandBox.add(brandSub);
        sidebar.add(brandBox, BorderLayout.NORTH);

        // Navigation Menu Buttons
        JPanel navMenu = new JPanel();
        navMenu.setLayout(new BoxLayout(navMenu, BoxLayout.Y_AXIS));
        navMenu.setBackground(AppConstants.COLOR_SIDEBAR);
        navMenu.setBorder(new EmptyBorder(10, 12, 10, 12));

        addNavItem(navMenu, "Dashboard", SCREEN_DASHBOARD);
        addNavItem(navMenu, "Table Management", SCREEN_TABLES);
        addNavItem(navMenu, "Menu Catalog", SCREEN_MENU);
        addNavItem(navMenu, "Order Processing", SCREEN_ORDERS);
        addNavItem(navMenu, "Billing & Invoicing", SCREEN_BILLING);
        addNavItem(navMenu, "Payment History", SCREEN_PAYMENTS);

        sidebar.add(navMenu, BorderLayout.CENTER);

        // Sidebar Bottom Footer: Staff Login/Session, DB Settings & System Status
        JPanel footerBox = new JPanel();
        footerBox.setLayout(new BoxLayout(footerBox, BoxLayout.Y_AXIS));
        footerBox.setBackground(AppConstants.COLOR_SIDEBAR);
        footerBox.setBorder(new EmptyBorder(14, 16, 16, 16));

        userSessionLabel = new JLabel("Staff: Not Logged In");
        userSessionLabel.setFont(AppConstants.FONT_SMALL);
        userSessionLabel.setForeground(new Color(148, 163, 184));
        userSessionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebarLoginBtn = UIUtils.createPrimaryButton("Login");
        sidebarLoginBtn.setMaximumSize(new Dimension(Short.MAX_VALUE, 36));
        sidebarLoginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarLoginBtn.addActionListener(e -> handleAuthButtonClick());

        JButton dbConfigBtn = new JButton("Database Settings");
        dbConfigBtn.setFont(AppConstants.FONT_SMALL);
        dbConfigBtn.setBackground(new Color(30, 41, 59));
        dbConfigBtn.setForeground(new Color(226, 232, 240));
        dbConfigBtn.setFocusPainted(false);
        dbConfigBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        dbConfigBtn.setMaximumSize(new Dimension(Short.MAX_VALUE, 32));
        dbConfigBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        dbConfigBtn.addActionListener(e -> showDatabaseConfigDialog());

        statusLabel = new JLabel("System Ready");
        statusLabel.setFont(AppConstants.FONT_SMALL);
        statusLabel.setForeground(AppConstants.COLOR_SUCCESS);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        footerBox.add(userSessionLabel);
        footerBox.add(Box.createVerticalStrut(6));
        footerBox.add(sidebarLoginBtn);
        footerBox.add(Box.createVerticalStrut(10));
        footerBox.add(dbConfigBtn);
        footerBox.add(Box.createVerticalStrut(8));
        footerBox.add(statusLabel);

        sidebar.add(footerBox, BorderLayout.SOUTH);
        add(sidebar, BorderLayout.WEST);
    }

    private void addNavItem(JPanel container, String text, String screenKey) {
        JButton btn = new JButton(text);
        btn.setFont(AppConstants.FONT_REGULAR_BOLD);
        btn.setForeground(new Color(203, 213, 225)); // Slate 300
        btn.setBackground(AppConstants.COLOR_SIDEBAR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Short.MAX_VALUE, 44));
        btn.setBorder(new EmptyBorder(10, 16, 10, 16));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.getBackground() != AppConstants.COLOR_PRIMARY) {
                    btn.setBackground(AppConstants.COLOR_SIDEBAR_HOVER);
                }
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (btn.getBackground() != AppConstants.COLOR_PRIMARY) {
                    btn.setBackground(AppConstants.COLOR_SIDEBAR);
                }
            }
        });

        btn.addActionListener(e -> navigateTo(screenKey));

        navButtons.put(screenKey, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(6));
    }

    private void initScreens() {
        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);
        cardsPanel.setBackground(AppConstants.COLOR_BACKGROUND);

        dashboardPanel = new DashboardPanel(this, tableService, menuService, orderService, billingService);
        tablePanel = new TableManagementPanel(this, tableService);
        menuPanel = new MenuManagementPanel(this, menuService);
        orderPanel = new OrderManagementPanel(this, orderService, tableService, menuService);
        billingPanel = new BillingPanel(this, billingService, orderService, tableService);
        paymentsPanel = new PaymentHistoryPanel(this, billingService, orderService);

        cardsPanel.add(dashboardPanel, SCREEN_DASHBOARD);
        cardsPanel.add(tablePanel, SCREEN_TABLES);
        cardsPanel.add(menuPanel, SCREEN_MENU);
        cardsPanel.add(orderPanel, SCREEN_ORDERS);
        cardsPanel.add(billingPanel, SCREEN_BILLING);
        cardsPanel.add(paymentsPanel, SCREEN_PAYMENTS);

        add(cardsPanel, BorderLayout.CENTER);
    }

    private void showScreen(String screenKey) {
        cardLayout.show(cardsPanel, screenKey);

        // Highlight active nav button
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (entry.getKey().equals(screenKey)) {
                btn.setBackground(AppConstants.COLOR_PRIMARY);
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(AppConstants.COLOR_SIDEBAR);
                btn.setForeground(new Color(203, 213, 225));
            }
        }
    }

    public void navigateTo(String screenKey) {
        showScreen(screenKey);

        // Trigger contextual screen refresh
        switch (screenKey) {
            case SCREEN_DASHBOARD: dashboardPanel.refreshData(); break;
            case SCREEN_TABLES: tablePanel.loadTableData(); break;
            case SCREEN_MENU: menuPanel.loadMenuData(); break;
            case SCREEN_ORDERS: orderPanel.reloadDropdowns(); break;
            case SCREEN_BILLING: billingPanel.loadOrdersForBilling(); break;
            case SCREEN_PAYMENTS: paymentsPanel.loadPaymentHistory(); break;
        }
    }

    public void navigateToOrderForTable(int tableId) {
        navigateTo(SCREEN_ORDERS);
        orderPanel.prepareOrderForTable(tableId);
    }

    public void navigateToBillingForOrder(int orderId) {
        navigateTo(SCREEN_BILLING);
        billingPanel.selectOrderById(orderId);
    }

    public void setConnectionStatus(boolean connected) {
        if (connected) {
            statusLabel.setText("MySQL Connected");
            statusLabel.setForeground(AppConstants.COLOR_SUCCESS);
        } else {
            statusLabel.setText("MySQL Disconnected");
            statusLabel.setForeground(AppConstants.COLOR_DANGER);
        }
    }

    public void showDatabaseConfigDialog() {
        JDialog dialog = new JDialog(this, "MySQL Database Settings", true);
        dialog.setSize(440, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(15, 15));
        dialog.getContentPane().setBackground(AppConstants.COLOR_BACKGROUND);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 14));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(20, 25, 10, 25));

        JTextField hostField = UIUtils.createStyledTextField(15);
        hostField.setText(DatabaseConfig.getHost());

        JTextField portField = UIUtils.createStyledTextField(15);
        portField.setText(DatabaseConfig.getPort());

        JTextField dbNameField = UIUtils.createStyledTextField(15);
        dbNameField.setText(DatabaseConfig.getDbName());

        JTextField userField = UIUtils.createStyledTextField(15);
        userField.setText(DatabaseConfig.getUsername());

        JPasswordField passField = new JPasswordField(DatabaseConfig.getPassword());
        passField.setFont(AppConstants.FONT_REGULAR);
        passField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppConstants.COLOR_CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        form.add(new JLabel("Host:"));
        form.add(hostField);
        form.add(new JLabel("Port:"));
        form.add(portField);
        form.add(new JLabel("Database Name:"));
        form.add(dbNameField);
        form.add(new JLabel("Username:"));
        form.add(userField);
        form.add(new JLabel("Password:"));
        form.add(passField);

        dialog.add(form, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 15));
        btnRow.setBackground(Color.WHITE);

        JButton testBtn = UIUtils.createSecondaryButton("Test Connection");
        JButton saveBtn = UIUtils.createPrimaryButton("Save & Connect");
        JButton cancelBtn = UIUtils.createSecondaryButton("Cancel");

        testBtn.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            boolean ok = DatabaseConnection.testConnection(
                    hostField.getText().trim(),
                    portField.getText().trim(),
                    dbNameField.getText().trim(),
                    userField.getText().trim(),
                    new String(passField.getPassword()),
                    sb
            );
            if (ok) {
                UIUtils.showSuccess(dialog, sb.toString());
            } else {
                UIUtils.showError(dialog, sb.toString());
            }
        });

        saveBtn.addActionListener(e -> {
            DatabaseConfig.setHost(hostField.getText().trim());
            DatabaseConfig.setPort(portField.getText().trim());
            DatabaseConfig.setDbName(dbNameField.getText().trim());
            DatabaseConfig.setUsername(userField.getText().trim());
            DatabaseConfig.setPassword(new String(passField.getPassword()));
            DatabaseConfig.saveConfig();

            DatabaseConnection.closeConnection();
            StringBuilder sb = new StringBuilder();
            boolean ok = DatabaseConnection.testConnection(sb);
            if (ok) {
                statusLabel.setText("MySQL Connected");
                statusLabel.setForeground(AppConstants.COLOR_SUCCESS);
                UIUtils.showSuccess(dialog, "Settings saved and connected successfully!");
                dialog.dispose();
                navigateTo(SCREEN_DASHBOARD);
            } else {
                statusLabel.setText("MySQL Disconnected");
                statusLabel.setForeground(AppConstants.COLOR_DANGER);
                UIUtils.showWarning(dialog, "Saved, but connection failed:\n" + sb.toString());
                dialog.dispose();
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        btnRow.add(testBtn);
        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);
        dialog.add(btnRow, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    public AuthService getAuthService() {
        return authService;
    }

    public void handleAuthButtonClick() {
        if (authService.isLoggedIn()) {
            User current = authService.getCurrentUser();
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Logged in as " + current.getName() + " (" + current.getRole() + ").\n" +
                            "Do you want to log out?",
                    "Confirm Logout",
                    JOptionPane.YES_NO_OPTION
            );
            if (choice == JOptionPane.YES_OPTION) {
                authService.logout();
                updateAuthUI();
                UIUtils.showSuccess(this, "You have been logged out.");
            }
        } else {
            openLoginDialog();
        }
    }

    public void openLoginDialog() {
        LoginDialog loginDialog = new LoginDialog(this, authService);
        loginDialog.setVisible(true);
        updateAuthUI();
    }

    public void updateAuthUI() {
        User current = authService.getCurrentUser();
        if (current != null) {
            userSessionLabel.setText("Staff: " + current.getUsername() + " (" + current.getRole() + ")");
            userSessionLabel.setForeground(AppConstants.COLOR_SUCCESS);
            sidebarLoginBtn.setText("Logout (" + current.getUsername() + ")");
        } else {
            userSessionLabel.setText("Staff: Not Logged In");
            userSessionLabel.setForeground(new Color(148, 163, 184));
            sidebarLoginBtn.setText("Login");
        }
        if (dashboardPanel != null) {
            dashboardPanel.updateAuthStatus(current);
        }
    }
}

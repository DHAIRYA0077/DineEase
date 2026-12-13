package ui;

import model.Order;
import model.User;
import service.BillingService;
import service.MenuService;
import service.OrderService;
import service.TableService;
import utils.AppConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Dashboard Panel displaying key restaurant performance metrics and active orders.
 * Shows: Total Tables, Available Tables, Occupied Tables, Total Menu Items,
 * Active Orders, and Today's Revenue.
 */
public class DashboardPanel extends JPanel {
    private final TableService tableService;
    private final MenuService menuService;
    private final OrderService orderService;
    private final BillingService billingService;
    private final MainFrame mainFrame;

    private JPanel metricsGrid;
    private JTable recentOrdersTable;
    private DefaultTableModel ordersTableModel;
    private JButton loginBtn;

    public DashboardPanel(MainFrame mainFrame, TableService tableService, MenuService menuService,
                          OrderService orderService, BillingService billingService) {
        this.mainFrame = mainFrame;
        this.tableService = tableService;
        this.menuService = menuService;
        this.orderService = orderService;
        this.billingService = billingService;

        setLayout(new BorderLayout(20, 20));
        setBackground(AppConstants.COLOR_BACKGROUND);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        initComponents();
    }

    private void initComponents() {
        // Top Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);
        JLabel titleLabel = new JLabel("Restaurant Dashboard");
        titleLabel.setFont(AppConstants.FONT_HEADER_LARGE);
        titleLabel.setForeground(AppConstants.COLOR_TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Real-time overview of tables, active orders, and sales performance");
        subtitleLabel.setFont(AppConstants.FONT_REGULAR);
        subtitleLabel.setForeground(AppConstants.COLOR_TEXT_MUTED);

        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);
        headerPanel.add(titleBox, BorderLayout.WEST);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerActions.setOpaque(false);

        loginBtn = UIUtils.createPrimaryButton("Login");
        loginBtn.addActionListener(e -> mainFrame.handleAuthButtonClick());
        headerActions.add(loginBtn);

        JButton refreshBtn = UIUtils.createSecondaryButton("Refresh Data");
        refreshBtn.addActionListener(e -> refreshData());
        headerActions.add(refreshBtn);

        headerPanel.add(headerActions, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Center Content: Metrics Cards on Top, Active Orders on Bottom
        JPanel centerPanel = new JPanel(new BorderLayout(0, 25));
        centerPanel.setOpaque(false);

        metricsGrid = new JPanel(new GridLayout(2, 3, 18, 18));
        metricsGrid.setOpaque(false);
        centerPanel.add(metricsGrid, BorderLayout.NORTH);

        // Active Orders Table Card
        JPanel tableCard = UIUtils.createCardPanel();
        tableCard.setLayout(new BorderLayout(10, 15));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        JLabel tableTitle = new JLabel("Current Active Orders");
        tableTitle.setFont(AppConstants.FONT_TITLE);
        tableTitle.setForeground(AppConstants.COLOR_TEXT_PRIMARY);

        JButton goToOrdersBtn = UIUtils.createPrimaryButton("Manage Orders");
        goToOrdersBtn.addActionListener(e -> mainFrame.navigateTo(MainFrame.SCREEN_ORDERS));

        tableHeader.add(tableTitle, BorderLayout.WEST);
        tableHeader.add(goToOrdersBtn, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);

        String[] cols = {"Order ID", "Table", "Customer", "Items Count", "Total (₹)", "Status", "Order Time"};
        ordersTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        recentOrdersTable = new JTable(ordersTableModel);
        UIUtils.styleTable(recentOrdersTable);
        JScrollPane scrollPane = new JScrollPane(recentOrdersTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        tableCard.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(tableCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    public void refreshData() {
        try {
            int totalTables = tableService.getTotalTablesCount();
            int availableTables = tableService.getAvailableTablesCount();
            int occupiedTables = tableService.getOccupiedTablesCount();
            int totalMenuItems = menuService.getTotalMenuItemsCount();
            int activeOrders = orderService.getActiveOrdersCount();
            double todayRevenue = billingService.getTodayRevenue();

            metricsGrid.removeAll();
            metricsGrid.add(UIUtils.createMetricCard("Total Tables", String.valueOf(totalTables),
                    AppConstants.COLOR_PRIMARY, "Configured in restaurant"));
            metricsGrid.add(UIUtils.createMetricCard("Available Tables", String.valueOf(availableTables),
                    AppConstants.COLOR_SUCCESS, "Ready for customers"));
            metricsGrid.add(UIUtils.createMetricCard("Occupied Tables", String.valueOf(occupiedTables),
                    AppConstants.COLOR_WARNING, "Currently dining"));
            metricsGrid.add(UIUtils.createMetricCard("Menu Items", String.valueOf(totalMenuItems),
                    new Color(139, 92, 246), "Food & Beverage items"));
            metricsGrid.add(UIUtils.createMetricCard("Active Orders", String.valueOf(activeOrders),
                    new Color(14, 165, 233), "Pending & preparing"));
            metricsGrid.add(UIUtils.createMetricCard("Today's Revenue", String.format("₹%.2f", todayRevenue),
                    AppConstants.COLOR_SUCCESS, "Total settled bills today"));

            metricsGrid.revalidate();
            metricsGrid.repaint();

            // Refresh recent orders
            ordersTableModel.setRowCount(0);
            List<Order> activeList = orderService.getActiveOrders();
            for (Order o : activeList) {
                String custName = o.getCustomer() != null ? o.getCustomer().getName() : "Walk-in Guest";
                ordersTableModel.addRow(new Object[]{
                        "#" + o.getOrderId(),
                        o.getTableNumber() != null ? o.getTableNumber() : "T-" + o.getTableId(),
                        custName,
                        o.getItems().size(),
                        String.format("%.2f", o.getTotalAmount()),
                        o.getOrderStatus(),
                        o.getCreatedAt() != null ? o.getCreatedAt().toString().substring(11, 16) : "Just now"
                });
            }

        } catch (SQLException ex) {
            UIUtils.showError(this, "Failed to load dashboard data: " + ex.getMessage());
        }
    }

    public void updateAuthStatus(User currentUser) {
        if (loginBtn == null) return;
        if (currentUser != null) {
            loginBtn.setText("Logout (" + currentUser.getUsername() + ")");
            loginBtn.setToolTipText("Logged in as " + currentUser.getName() + " (" + currentUser.getRole() + ")");
        } else {
            loginBtn.setText("Login");
            loginBtn.setToolTipText("Sign in with staff credentials");
        }
    }
}

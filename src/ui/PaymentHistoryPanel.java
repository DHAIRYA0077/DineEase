package ui;

import model.Bill;
import model.Order;
import model.Payment;
import service.BillingService;
import service.OrderService;
import utils.AppConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Payment History Screen.
 * Displays all completed transactions, payment methods, transaction references,
 * total collected revenues, and allows re-printing of historical receipts.
 */
public class PaymentHistoryPanel extends JPanel {
    private final MainFrame mainFrame;
    private final BillingService billingService;
    private final OrderService orderService;

    private JTable paymentsTable;
    private DefaultTableModel tableModel;
    private JLabel totalRevenueLabel;
    private JTextField searchField;
    private JComboBox<String> methodFilterCombo;

    public PaymentHistoryPanel(MainFrame mainFrame, BillingService billingService, OrderService orderService) {
        this.mainFrame = mainFrame;
        this.billingService = billingService;
        this.orderService = orderService;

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
        JLabel titleLabel = new JLabel("Payment History & Auditing");
        titleLabel.setFont(AppConstants.FONT_HEADER_LARGE);
        titleLabel.setForeground(AppConstants.COLOR_TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Track all customer financial transactions, payment modes, and view historical receipts");
        subtitleLabel.setFont(AppConstants.FONT_REGULAR);
        subtitleLabel.setForeground(AppConstants.COLOR_TEXT_MUTED);

        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);
        headerPanel.add(titleBox, BorderLayout.WEST);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerRight.setOpaque(false);

        JButton refreshBtn = UIUtils.createSecondaryButton("Refresh Data");
        refreshBtn.addActionListener(e -> loadPaymentHistory());
        headerRight.add(refreshBtn);

        headerPanel.add(headerRight, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Center Card
        JPanel card = UIUtils.createCardPanel();
        card.setLayout(new BorderLayout(15, 15));

        // Toolbar: Search, Filter & Total Revenue KPI
        JPanel toolbar = new JPanel(new BorderLayout(10, 10));
        toolbar.setOpaque(false);

        JPanel leftFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftFilters.setOpaque(false);

        searchField = UIUtils.createStyledTextField(16);
        searchField.setToolTipText("Filter by Bill # or Reference");
        JButton searchBtn = UIUtils.createPrimaryButton("Search");
        searchBtn.addActionListener(e -> filterData());

        methodFilterCombo = UIUtils.createStyledComboBox(new String[]{"All Payment Modes", "CASH", "UPI", "CARD"});
        methodFilterCombo.addActionListener(e -> filterData());

        leftFilters.add(new JLabel("Search:"));
        leftFilters.add(searchField);
        leftFilters.add(searchBtn);
        leftFilters.add(new JLabel("  Payment Mode:"));
        leftFilters.add(methodFilterCombo);

        toolbar.add(leftFilters, BorderLayout.WEST);

        totalRevenueLabel = new JLabel("Total Revenue: ₹0.00");
        totalRevenueLabel.setFont(AppConstants.FONT_TITLE);
        totalRevenueLabel.setForeground(AppConstants.COLOR_SUCCESS);
        toolbar.add(totalRevenueLabel, BorderLayout.EAST);

        card.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] cols = {"Payment ID", "Bill Number", "Payment Mode", "Amount Paid (₹)", "Status", "Txn Reference", "Date & Time"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        paymentsTable = new JTable(tableModel);
        UIUtils.styleTable(paymentsTable);
        paymentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(paymentsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        card.add(scrollPane, BorderLayout.CENTER);

        // Bottom Controls
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        bottomBar.setOpaque(false);

        JButton viewReceiptBtn = UIUtils.createPrimaryButton("View / Print Selected Receipt");
        viewReceiptBtn.addActionListener(e -> handleViewSelectedReceipt());
        bottomBar.add(viewReceiptBtn);

        card.add(bottomBar, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
    }

    public void loadPaymentHistory() {
        try {
            List<Payment> list = billingService.getAllPayments();
            renderPayments(list);
        } catch (SQLException ex) {
            UIUtils.showError(this, "Failed to load payment history: " + ex.getMessage());
        }
    }

    private void renderPayments(List<Payment> list) {
        tableModel.setRowCount(0);
        double totalSum = 0.0;

        for (Payment p : list) {
            totalSum += p.getAmountPaid();
            tableModel.addRow(new Object[]{
                    p.getPaymentId(),
                    p.getBillNumber() != null ? p.getBillNumber() : "Bill #" + p.getBillId(),
                    p.getPaymentMethod(),
                    String.format("%.2f", p.getAmountPaid()),
                    p.getPaymentStatus(),
                    p.getTransactionReference(),
                    p.getPaymentDate() != null ? p.getPaymentDate().toString() : "Recent"
            });
        }

        totalRevenueLabel.setText(String.format("Total Recorded Revenue: ₹%.2f", totalSum));
    }

    private void filterData() {
        String query = searchField.getText().trim().toLowerCase();
        String selectedMethod = (String) methodFilterCombo.getSelectedItem();

        try {
            List<Payment> all = billingService.getAllPayments();
            List<Payment> filtered = new java.util.ArrayList<>();

            for (Payment p : all) {
                boolean matchQuery = query.isEmpty() ||
                        (p.getBillNumber() != null && p.getBillNumber().toLowerCase().contains(query)) ||
                        (p.getTransactionReference() != null && p.getTransactionReference().toLowerCase().contains(query));

                boolean matchMethod = selectedMethod == null ||
                        "All Payment Modes".equals(selectedMethod) ||
                        p.getPaymentMethod().name().equalsIgnoreCase(selectedMethod);

                if (matchQuery && matchMethod) {
                    filtered.add(p);
                }
            }
            renderPayments(filtered);

        } catch (SQLException ex) {
            UIUtils.showError(this, "Filter error: " + ex.getMessage());
        }
    }

    private void handleViewSelectedReceipt() {
        int row = paymentsTable.getSelectedRow();
        if (row == -1) {
            UIUtils.showWarning(this, "Please select a payment from the list to view its receipt.");
            return;
        }

        String billNum = String.valueOf(tableModel.getValueAt(row, 1));
        try {
            List<Bill> bills = billingService.getAllBills();
            Bill targetBill = null;
            for (Bill b : bills) {
                if (b.getBillNumber() != null && b.getBillNumber().equals(billNum)) {
                    targetBill = b;
                    break;
                }
            }

            if (targetBill != null) {
                Order order = orderService.getOrderById(targetBill.getOrderId());
                Payment payment = new Payment();
                payment.setBillNumber(targetBill.getBillNumber());
                payment.setAmountPaid(targetBill.getFinalAmount());
                payment.setPaymentMethod(model.PaymentMethod.fromString(String.valueOf(tableModel.getValueAt(row, 2))));
                Object txnRefObj = tableModel.getValueAt(row, 5);
                payment.setTransactionReference(txnRefObj != null ? String.valueOf(txnRefObj) : "");

                String receipt = billingService.generateReceiptText(targetBill, order, payment);
                ReceiptDialog dialog = new ReceiptDialog((Frame) SwingUtilities.getWindowAncestor(this), receipt, billNum);
                dialog.setVisible(true);
            } else {
                UIUtils.showError(this, "Could not find bill details for " + billNum);
            }
        } catch (SQLException ex) {
            UIUtils.showError(this, "Error fetching bill: " + ex.getMessage());
        }
    }
}

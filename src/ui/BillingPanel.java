package ui;

import model.*;
import service.BillingService;
import service.OrderService;
import service.TableService;
import utils.AppConstants;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Billing and Invoicing Management Screen.
 * Demonstrates:
 * 1. Automatic bill calculation: Subtotal + Tax - Discount = Final Amount.
 * 2. Polymorphic Tax and Discount strategies (Overriding & Overloading).
 * 3. Transaction-safe payment confirmation via JDBC commit/rollback.
 * 4. Automatic release of dining table after payment completion.
 * 5. Generation and display of printable receipts.
 */
public class BillingPanel extends JPanel {
    private final MainFrame mainFrame;
    private final BillingService billingService;
    private final OrderService orderService;
    private final TableService tableService;

    private JComboBox<OrderEntry> activeOrdersCombo;
    private JLabel billNumberLabel;
    private JLabel tableInfoLabel;
    private JLabel customerInfoLabel;

    private JTable billItemsTable;
    private DefaultTableModel itemsTableModel;

    // Calculation Controls
    private JComboBox<String> taxRateCombo;
    private JComboBox<String> discountTypeCombo;
    private JTextField customDiscountField;

    private JLabel lblSubtotalVal;
    private JLabel lblTaxVal;
    private JLabel lblDiscountVal;
    private JLabel lblFinalAmountVal;
    private JLabel lblStatusBadge;

    private JButton confirmPaymentBtn;
    private JButton printReceiptBtn;

    private Order loadedOrder;
    private Bill currentBill;
    private boolean isLoadingOrders = false;

    private static class OrderEntry {
        final Order order;
        OrderEntry(Order order) { this.order = order; }
        @Override
        public String toString() {
            String cust = (order.getCustomer() != null && order.getCustomer().getName() != null) ?
                    order.getCustomer().getName() : "Guest";
            return String.format("Order #%d | Table %s | %s | ₹%.2f",
                    order.getOrderId(), order.getTableNumber(), cust, order.getTotalAmount());
        }
    }

    public BillingPanel(MainFrame mainFrame, BillingService billingService,
                        OrderService orderService, TableService tableService) {
        this.mainFrame = mainFrame;
        this.billingService = billingService;
        this.orderService = orderService;
        this.tableService = tableService;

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
        JLabel titleLabel = new JLabel("Billing & Invoice Settlement");
        titleLabel.setFont(AppConstants.FONT_HEADER_LARGE);
        titleLabel.setForeground(AppConstants.COLOR_TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Calculate taxes, apply discounts, settle customer bills, and release dining tables");
        subtitleLabel.setFont(AppConstants.FONT_REGULAR);
        subtitleLabel.setForeground(AppConstants.COLOR_TEXT_MUTED);

        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);
        headerPanel.add(titleBox, BorderLayout.WEST);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerRight.setOpaque(false);

        activeOrdersCombo = new JComboBox<>();
        activeOrdersCombo.setPreferredSize(new Dimension(320, 34));
        activeOrdersCombo.addActionListener(e -> {
            if (!isLoadingOrders) {
                handleSelectOrder();
            }
        });
        headerRight.add(new JLabel("Active Order:"));
        headerRight.add(activeOrdersCombo);

        JButton refreshBtn = UIUtils.createSecondaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadOrdersForBilling());
        headerRight.add(refreshBtn);

        headerPanel.add(headerRight, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Center Split: Left Invoice Details Table & Right Calculation Summary Card
        JPanel centerGrid = new JPanel(new GridLayout(1, 2, 20, 0));
        centerGrid.setOpaque(false);

        // ------------------ LEFT CARD: BILL INFO & ORDER ITEMS ------------------
        JPanel leftCard = UIUtils.createCardPanel();
        leftCard.setLayout(new BorderLayout(12, 12));

        // Invoice metadata bar
        JPanel metaPanel = new JPanel(new GridLayout(2, 2, 10, 8));
        metaPanel.setOpaque(false);
        metaPanel.setBorder(new EmptyBorder(0, 0, 10, 0));

        billNumberLabel = new JLabel("Bill Number: ---");
        billNumberLabel.setFont(AppConstants.FONT_REGULAR_BOLD);

        tableInfoLabel = new JLabel("Table: ---");
        tableInfoLabel.setFont(AppConstants.FONT_REGULAR);

        customerInfoLabel = new JLabel("Customer: Walk-in Guest");
        customerInfoLabel.setFont(AppConstants.FONT_REGULAR);

        lblStatusBadge = new JLabel("Status: UNBILLED");
        lblStatusBadge.setFont(AppConstants.FONT_REGULAR_BOLD);
        lblStatusBadge.setForeground(AppConstants.COLOR_WARNING);

        metaPanel.add(billNumberLabel);
        metaPanel.add(lblStatusBadge);
        metaPanel.add(tableInfoLabel);
        metaPanel.add(customerInfoLabel);
        leftCard.add(metaPanel, BorderLayout.NORTH);

        // Items Table
        String[] cols = {"Item Name", "Price (₹)", "Quantity", "Total (₹)"};
        itemsTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        billItemsTable = new JTable(itemsTableModel);
        UIUtils.styleTable(billItemsTable);

        JScrollPane scrollPane = new JScrollPane(billItemsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        leftCard.add(scrollPane, BorderLayout.CENTER);

        centerGrid.add(leftCard);

        // ------------------ RIGHT CARD: TAX, DISCOUNT & PAYMENT SUMMARY ------------------
        JPanel rightCard = UIUtils.createCardPanel();
        rightCard.setLayout(new BorderLayout(15, 15));

        JLabel rightTitle = new JLabel("Payment Summary & Calculation");
        rightTitle.setFont(AppConstants.FONT_SUBTITLE);
        rightTitle.setForeground(AppConstants.COLOR_TEXT_PRIMARY);
        rightCard.add(rightTitle, BorderLayout.NORTH);

        JPanel calcForm = new JPanel(new GridLayout(8, 2, 10, 12));
        calcForm.setOpaque(false);
        calcForm.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 1. Tax Selection (TaxCalculator Interface)
        taxRateCombo = UIUtils.createStyledComboBox(new String[]{
                "5.0% (Standard Restaurant GST)",
                "12.0% (AC Restaurant GST)",
                "18.0% (Special Service GST)",
                "0.0% (Zero Tax / Exempt)"
        });
        taxRateCombo.addActionListener(e -> recalculateBill());

        // 2. Discount Selection (Discount Abstract Class Hierarchy)
        discountTypeCombo = UIUtils.createStyledComboBox(new String[]{
                "No Discount",
                "10% Off (Percentage Discount)",
                "15% Off (Percentage Discount)",
                "20% Off (Percentage Discount)",
                "₹50 Flat Off (Flat Discount)",
                "₹100 Flat Off (Flat Discount)",
                "Custom Flat Amount..."
        });
        discountTypeCombo.addActionListener(e -> {
            boolean isCustom = discountTypeCombo.getSelectedIndex() == 6;
            customDiscountField.setEnabled(isCustom);
            recalculateBill();
        });

        customDiscountField = UIUtils.createStyledTextField(8);
        customDiscountField.setText("0.00");
        customDiscountField.setEnabled(false);
        customDiscountField.addActionListener(e -> recalculateBill());

        lblSubtotalVal = new JLabel("₹0.00");
        lblSubtotalVal.setFont(AppConstants.FONT_REGULAR_BOLD);

        lblTaxVal = new JLabel("+ ₹0.00");
        lblTaxVal.setFont(AppConstants.FONT_REGULAR_BOLD);
        lblTaxVal.setForeground(AppConstants.COLOR_WARNING);

        lblDiscountVal = new JLabel("- ₹0.00");
        lblDiscountVal.setFont(AppConstants.FONT_REGULAR_BOLD);
        lblDiscountVal.setForeground(AppConstants.COLOR_SUCCESS);

        lblFinalAmountVal = new JLabel("₹0.00");
        lblFinalAmountVal.setFont(AppConstants.FONT_CARD_METRIC);
        lblFinalAmountVal.setForeground(AppConstants.COLOR_PRIMARY);

        calcForm.add(new JLabel("Subtotal:"));
        calcForm.add(lblSubtotalVal);

        calcForm.add(new JLabel("Tax Rate (GST):"));
        calcForm.add(taxRateCombo);

        calcForm.add(new JLabel("Calculated Tax:"));
        calcForm.add(lblTaxVal);

        calcForm.add(new JLabel("Discount Strategy:"));
        calcForm.add(discountTypeCombo);

        calcForm.add(new JLabel("Custom Discount (₹):"));
        calcForm.add(customDiscountField);

        calcForm.add(new JLabel("Calculated Discount:"));
        calcForm.add(lblDiscountVal);

        calcForm.add(new JSeparator());
        calcForm.add(new JSeparator());

        calcForm.add(new JLabel("TOTAL PAYABLE AMOUNT:"));
        calcForm.add(lblFinalAmountVal);

        rightCard.add(calcForm, BorderLayout.CENTER);

        // Bottom Action Buttons
        JPanel actionsRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        actionsRow.setOpaque(false);

        printReceiptBtn = UIUtils.createSecondaryButton("Print / Save Receipt");
        printReceiptBtn.setEnabled(false);
        printReceiptBtn.addActionListener(e -> handleShowReceipt());

        confirmPaymentBtn = UIUtils.createSuccessButton("Confirm Payment & Release Table");
        confirmPaymentBtn.setEnabled(false);
        confirmPaymentBtn.addActionListener(e -> handleConfirmPayment());

        actionsRow.add(printReceiptBtn);
        actionsRow.add(confirmPaymentBtn);
        rightCard.add(actionsRow, BorderLayout.SOUTH);

        centerGrid.add(rightCard);
        add(centerGrid, BorderLayout.CENTER);
    }

    public void loadOrdersForBilling() {
        isLoadingOrders = true;
        try {
            activeOrdersCombo.removeAllItems();
            List<Order> orders = orderService.getAllOrders();
            for (Order o : orders) {
                activeOrdersCombo.addItem(new OrderEntry(o));
            }
        } catch (SQLException ex) {
            UIUtils.showError(this, "Failed to load orders: " + ex.getMessage());
        } finally {
            isLoadingOrders = false;
        }
        handleSelectOrder();
    }

    public void selectOrderById(int orderId) {
        loadOrdersForBilling();
        for (int i = 0; i < activeOrdersCombo.getItemCount(); i++) {
            OrderEntry entry = activeOrdersCombo.getItemAt(i);
            if (entry.order.getOrderId() == orderId) {
                activeOrdersCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void handleSelectOrder() {
        OrderEntry entry = (OrderEntry) activeOrdersCombo.getSelectedItem();
        if (entry == null) {
            clearBillingView();
            return;
        }

        try {
            loadedOrder = orderService.getOrderById(entry.order.getOrderId());
            if (loadedOrder == null) return;

            tableInfoLabel.setText("Table: " + (loadedOrder.getTableNumber() != null ? loadedOrder.getTableNumber() : "ID " + loadedOrder.getTableId()));
            String cust = (loadedOrder.getCustomer() != null && loadedOrder.getCustomer().getName() != null) ?
                    loadedOrder.getCustomer().getName() + " (" + loadedOrder.getCustomer().getPhone() + ")" : "Walk-in Guest";
            customerInfoLabel.setText("Customer: " + cust);

            // Populate items table
            itemsTableModel.setRowCount(0);
            for (OrderItem it : loadedOrder.getItems()) {
                itemsTableModel.addRow(new Object[]{
                        it.getItemName(),
                        String.format("%.2f", it.getUnitPrice()),
                        it.getQuantity(),
                        String.format("%.2f", it.getSubtotal())
                });
            }

            // Check if existing bill exists
            Bill existingBill = billingService.getBillByOrderId(loadedOrder.getOrderId());
            if (existingBill != null) {
                currentBill = existingBill;
                billNumberLabel.setText("Bill Number: " + currentBill.getBillNumber());
                lblStatusBadge.setText("Status: " + currentBill.getBillStatus());
                boolean isPaid = currentBill.getBillStatus() == BillStatus.PAID;
                lblStatusBadge.setForeground(isPaid ? AppConstants.COLOR_SUCCESS : AppConstants.COLOR_WARNING);

                // If already paid, disable further payment confirmation and lock calculation fields
                confirmPaymentBtn.setEnabled(!isPaid);
                taxRateCombo.setEnabled(!isPaid);
                discountTypeCombo.setEnabled(!isPaid);
                customDiscountField.setEnabled(!isPaid && discountTypeCombo.getSelectedIndex() == 6);
                printReceiptBtn.setEnabled(true);

                if (isPaid) {
                    lblSubtotalVal.setText(String.format("₹%.2f", currentBill.getSubtotal()));
                    lblTaxVal.setText(String.format("+ ₹%.2f (%.1f%%)", currentBill.getTaxAmount(), currentBill.getTaxPercentage()));
                    lblDiscountVal.setText(String.format("- ₹%.2f", currentBill.getDiscountAmount()));
                    lblFinalAmountVal.setText(String.format("₹%.2f", currentBill.getFinalAmount()));
                    return;
                }
            } else {
                currentBill = null;
                billNumberLabel.setText("Bill Number: (Will be generated)");
                lblStatusBadge.setText("Status: UNBILLED (Pending)");
                lblStatusBadge.setForeground(AppConstants.COLOR_WARNING);
                confirmPaymentBtn.setEnabled(true);
                taxRateCombo.setEnabled(true);
                discountTypeCombo.setEnabled(true);
                customDiscountField.setEnabled(discountTypeCombo.getSelectedIndex() == 6);
                printReceiptBtn.setEnabled(false);
            }

            recalculateBill();

        } catch (SQLException ex) {
            UIUtils.showError(this, "Failed to load order billing details: " + ex.getMessage());
        }
    }

    private void clearBillingView() {
        billNumberLabel.setText("Bill Number: ---");
        tableInfoLabel.setText("Table: ---");
        customerInfoLabel.setText("Customer: ---");
        lblStatusBadge.setText("Status: UNBILLED");
        itemsTableModel.setRowCount(0);
        lblSubtotalVal.setText("₹0.00");
        lblTaxVal.setText("+ ₹0.00");
        lblDiscountVal.setText("- ₹0.00");
        lblFinalAmountVal.setText("₹0.00");
        confirmPaymentBtn.setEnabled(false);
        printReceiptBtn.setEnabled(false);
    }

    private TaxCalculator getSelectedTaxCalculator() {
        double taxRate = 5.0;
        int taxIndex = taxRateCombo.getSelectedIndex();
        if (taxIndex == 1) taxRate = 12.0;
        else if (taxIndex == 2) taxRate = 18.0;
        else if (taxIndex == 3) taxRate = 0.0;
        return new DefaultTaxCalculator(taxRate);
    }

    private Discount getSelectedDiscount(boolean strictValidation) {
        int discIndex = discountTypeCombo.getSelectedIndex();
        switch (discIndex) {
            case 1: return new PercentageDiscount(10.0);
            case 2: return new PercentageDiscount(15.0);
            case 3: return new PercentageDiscount(20.0);
            case 4: return new FlatDiscount(50.0);
            case 5: return new FlatDiscount(100.0);
            case 6:
                String text = customDiscountField.getText().trim();
                double custom = 0.0;
                try {
                    custom = Double.parseDouble(text);
                } catch (NumberFormatException ex) {
                    if (strictValidation) {
                        throw new IllegalArgumentException("Please enter a valid numeric custom discount amount.");
                    }
                    return new FlatDiscount(0.0);
                }
                if (custom < 0) {
                    if (strictValidation) {
                        throw new IllegalArgumentException("Custom discount amount cannot be negative.");
                    }
                    custom = 0.0;
                }
                return new FlatDiscount(custom);
            default:
                return new NoDiscount();
        }
    }

    private void recalculateBill() {
        if (loadedOrder == null) return;
        if (currentBill != null && currentBill.getBillStatus() == BillStatus.PAID) return;

        double subtotal = loadedOrder.getTotalAmount();
        lblSubtotalVal.setText(String.format("₹%.2f", subtotal));

        // Determine TaxCalculator (Polymorphism)
        TaxCalculator taxCalc = getSelectedTaxCalculator();
        double taxAmt = taxCalc.calculateTax(subtotal);
        lblTaxVal.setText(String.format("+ ₹%.2f (%.1f%%)", taxAmt, taxCalc.getTaxRate()));

        // Determine Discount Strategy (Polymorphism)
        Discount discount = getSelectedDiscount(false);

        double discAmt = discount.calculateDiscount(subtotal);
        lblDiscountVal.setText(String.format("- ₹%.2f", discAmt));

        double finalAmount = Math.max(0.0, subtotal + taxAmt - discAmt);
        lblFinalAmountVal.setText(String.format("₹%.2f", finalAmount));

        // If active bill exists and is pending, update prepared bill
        if (currentBill != null && currentBill.getBillStatus() == BillStatus.PENDING) {
            currentBill.setSubtotal(subtotal);
            currentBill.computeTotals(taxCalc, discount);
        }
    }

    private void handleConfirmPayment() {
        if (loadedOrder == null) {
            UIUtils.showError(this, "No order selected.");
            return;
        }

        try {
            TaxCalculator taxCalc = getSelectedTaxCalculator();
            Discount discount = getSelectedDiscount(true);

            // Prepare or update bill in database
            currentBill = billingService.prepareBill(loadedOrder, taxCalc, discount);

            // Open Payment Modal Dialog
            showPaymentConfirmationDialog();

        } catch (IllegalArgumentException ex) {
            UIUtils.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            UIUtils.showError(this, "Error preparing bill: " + ex.getMessage());
        }
    }

    private void showPaymentConfirmationDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Payment Settlement - Bill " + currentBill.getBillNumber(), true);
        dialog.setSize(440, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(15, 15));
        dialog.getContentPane().setBackground(AppConstants.COLOR_BACKGROUND);

        JPanel content = new JPanel(new GridLayout(4, 2, 10, 14));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(20, 25, 10, 25));

        JLabel lblAmount = new JLabel(String.format("₹%.2f", currentBill.getFinalAmount()));
        lblAmount.setFont(AppConstants.FONT_TITLE);
        lblAmount.setForeground(AppConstants.COLOR_PRIMARY);

        JComboBox<PaymentMethod> methodCombo = UIUtils.createStyledComboBox(PaymentMethod.values());
        JTextField txnRefField = UIUtils.createStyledTextField(15);
        txnRefField.setText("TXN-" + System.currentTimeMillis() % 1000000);

        content.add(new JLabel("Final Payable Amount:"));
        content.add(lblAmount);
        content.add(new JLabel("Payment Mode: *"));
        content.add(methodCombo);
        content.add(new JLabel("Transaction Ref / Notes:"));
        content.add(txnRefField);
        content.add(new JLabel("Table Release Action:"));
        content.add(new JLabel("Auto Release Table " + loadedOrder.getTableNumber()));

        dialog.add(content, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 15));
        btnRow.setBackground(Color.WHITE);

        JButton payBtn = UIUtils.createSuccessButton("Confirm Payment & Settle");
        JButton cancelBtn = UIUtils.createSecondaryButton("Cancel");

        payBtn.addActionListener(e -> {
            PaymentMethod method = (PaymentMethod) methodCombo.getSelectedItem();
            String ref = txnRefField.getText().trim();

            try {
                // Execute transaction-safe atomic payment
                boolean settled = billingService.confirmPayment(
                        currentBill,
                        method,
                        ref,
                        loadedOrder.getTableId()
                );

                if (settled) {
                    dialog.dispose();
                    UIUtils.showSuccess(this,
                            "Payment of ₹" + String.format("%.2f", currentBill.getFinalAmount()) + " received successfully via " + method + "!\n" +
                                    "Table " + loadedOrder.getTableNumber() + " has been automatically released to AVAILABLE.");

                    // Refresh UI
                    billNumberLabel.setText("Bill Number: " + currentBill.getBillNumber());
                    lblStatusBadge.setText("Status: PAID");
                    lblStatusBadge.setForeground(AppConstants.COLOR_SUCCESS);
                    confirmPaymentBtn.setEnabled(false);
                    printReceiptBtn.setEnabled(true);

                    // Show Printable Receipt Dialog
                    handleShowReceipt();

                    // Refresh list of orders
                    loadOrdersForBilling();
                }
            } catch (SQLException ex) {
                UIUtils.showError(dialog, "Payment Transaction Failed: " + ex.getMessage() + "\nTransaction rolled back.");
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        btnRow.add(cancelBtn);
        btnRow.add(payBtn);
        dialog.add(btnRow, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void handleShowReceipt() {
        if (currentBill == null || loadedOrder == null) {
            UIUtils.showWarning(this, "No settled bill available to print.");
            return;
        }

        Payment payment = null;
        try {
            List<Payment> payList = billingService.getPaymentsByBillId(currentBill.getBillId());
            if (!payList.isEmpty()) {
                payment = payList.get(0);
            }
        } catch (Exception ignored) {}

        if (payment == null) {
            payment = new Payment();
            payment.setAmountPaid(currentBill.getFinalAmount());
            payment.setPaymentMethod(PaymentMethod.CASH);
        }

        String receipt = billingService.generateReceiptText(currentBill, loadedOrder, payment);
        ReceiptDialog receiptDialog = new ReceiptDialog((Frame) SwingUtilities.getWindowAncestor(this), receipt, currentBill.getBillNumber());
        receiptDialog.setVisible(true);
    }
}

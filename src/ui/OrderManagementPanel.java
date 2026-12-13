package ui;

import model.*;
import model.MenuItem; // Disambiguate from java.awt.MenuItem
import service.MenuService;
import service.OrderService;
import service.TableService;
import utils.AppConstants;
import utils.ValidationUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Order Management Screen.
 * Demonstrates:
 * 1. Customer order creation and dynamic item assignment.
 * 2. DSA Stack Undo mechanism for item additions, removals, and quantity modifications.
 * 3. Real-time running total calculations.
 * 4. Order status transitions (PENDING, PREPARING, COMPLETED).
 */
public class OrderManagementPanel extends JPanel {
    private final MainFrame mainFrame;
    private final OrderService orderService;
    private final TableService tableService;
    private final MenuService menuService;

    // Active working order (can be newly created or loaded from existing)
    private Order currentOrder;
    private boolean isExistingOrder;

    // Form Components
    private JComboBox<TableItem> tableCombo;
    private JTextField customerNameField;
    private JTextField customerPhoneField;
    private JComboBox<MenuItemEntry> menuItemCombo;
    private JSpinner quantitySpinner;
    private JLabel totalAmountLabel;
    private JComboBox<OrderStatus> statusSelectorCombo;
    private JButton undoBtn;

    // Table of current order line items
    private JTable orderItemsTable;
    private DefaultTableModel itemsTableModel;

    // Helper item classes for dropdowns
    private static class TableItem {
        final Table table;
        TableItem(Table table) { this.table = table; }
        @Override
        public String toString() {
            return String.format("%s (%d Seats) - [%s]", table.getTableNumber(), table.getSeatingCapacity(), table.getStatus());
        }
    }

    private static class MenuItemEntry {
        final MenuItem item;
        MenuItemEntry(MenuItem item) { this.item = item; }
        @Override
        public String toString() {
            return String.format("%s - ₹%.2f (%s)", item.getName(), item.getPrice(), item.getCategory());
        }
    }

    public OrderManagementPanel(MainFrame mainFrame, OrderService orderService,
                                TableService tableService, MenuService menuService) {
        this.mainFrame = mainFrame;
        this.orderService = orderService;
        this.tableService = tableService;
        this.menuService = menuService;

        this.currentOrder = new Order();
        this.isExistingOrder = false;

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
        JLabel titleLabel = new JLabel("Order Processing & Kitchen Dispatch");
        titleLabel.setFont(AppConstants.FONT_HEADER_LARGE);
        titleLabel.setForeground(AppConstants.COLOR_TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Build dine-in orders, add/modify food items, and track kitchen prep status");
        subtitleLabel.setFont(AppConstants.FONT_REGULAR);
        subtitleLabel.setForeground(AppConstants.COLOR_TEXT_MUTED);

        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);
        headerPanel.add(titleBox, BorderLayout.WEST);

        JPanel headerButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerButtons.setOpaque(false);

        JButton newOrderBtn = UIUtils.createPrimaryButton("+ New Order");
        newOrderBtn.addActionListener(e -> startNewOrder());
        headerButtons.add(newOrderBtn);

        JButton loadActiveBtn = UIUtils.createSecondaryButton("Select Existing Order");
        loadActiveBtn.addActionListener(e -> showSelectActiveOrderDialog());
        headerButtons.add(loadActiveBtn);

        headerPanel.add(headerButtons, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Center Split: Left Form (Table, Customer, Item Picker) & Right Order Summary
        JPanel centerGrid = new JPanel(new GridLayout(1, 2, 20, 0));
        centerGrid.setOpaque(false);

        // ------------------ LEFT CARD: ORDER DETAILS & ITEM PICKER ------------------
        JPanel leftCard = UIUtils.createCardPanel();
        leftCard.setLayout(new BorderLayout(15, 15));

        JLabel leftTitle = new JLabel("Table Allocation & Item Selection");
        leftTitle.setFont(AppConstants.FONT_SUBTITLE);
        leftTitle.setForeground(AppConstants.COLOR_TEXT_PRIMARY);
        leftCard.add(leftTitle, BorderLayout.NORTH);

        JPanel formBody = new JPanel();
        formBody.setLayout(new BoxLayout(formBody, BoxLayout.Y_AXIS));
        formBody.setOpaque(false);

        // 1. Table Selection
        JPanel pTable = new JPanel(new BorderLayout(8, 4));
        pTable.setOpaque(false);
        pTable.add(new JLabel("Dining Table: *"), BorderLayout.NORTH);
        tableCombo = new JComboBox<>();
        pTable.add(tableCombo, BorderLayout.CENTER);
        formBody.add(pTable);
        formBody.add(Box.createVerticalStrut(10));

        // 2. Customer Information
        JPanel pCust = new JPanel(new GridLayout(2, 2, 8, 8));
        pCust.setOpaque(false);
        customerNameField = UIUtils.createStyledTextField(12);
        customerPhoneField = UIUtils.createStyledTextField(12);
        pCust.add(new JLabel("Customer Name:"));
        pCust.add(new JLabel("Customer Phone:"));
        pCust.add(customerNameField);
        pCust.add(customerPhoneField);
        formBody.add(pCust);
        formBody.add(Box.createVerticalStrut(15));

        // Divider
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Short.MAX_VALUE, 2));
        formBody.add(sep);
        formBody.add(Box.createVerticalStrut(15));

        // 3. Add Item to Order
        JLabel itemPickerTitle = new JLabel("Add Dishes to Order");
        itemPickerTitle.setFont(AppConstants.FONT_REGULAR_BOLD);
        formBody.add(itemPickerTitle);
        formBody.add(Box.createVerticalStrut(8));

        JPanel pPicker = new JPanel(new BorderLayout(8, 4));
        pPicker.setOpaque(false);
        menuItemCombo = new JComboBox<>();
        pPicker.add(menuItemCombo, BorderLayout.CENTER);

        JPanel pQty = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pQty.setOpaque(false);
        pQty.add(new JLabel("Qty:"));
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
        ((JSpinner.DefaultEditor) quantitySpinner.getEditor()).getTextField().setColumns(3);
        pQty.add(quantitySpinner);

        JButton addItemBtn = UIUtils.createSuccessButton("Add to Order");
        addItemBtn.addActionListener(e -> handleAddItem());
        pQty.add(addItemBtn);

        pPicker.add(pQty, BorderLayout.EAST);
        formBody.add(pPicker);
        formBody.add(Box.createVerticalStrut(20));

        // Order Status
        JPanel pStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pStatus.setOpaque(false);
        pStatus.add(new JLabel("Kitchen Order Status:"));
        statusSelectorCombo = UIUtils.createStyledComboBox(OrderStatus.values());
        statusSelectorCombo.setSelectedItem(OrderStatus.PENDING);
        pStatus.add(statusSelectorCombo);
        formBody.add(pStatus);

        leftCard.add(formBody, BorderLayout.CENTER);
        centerGrid.add(leftCard);

        // ------------------ RIGHT CARD: CURRENT ORDER ITEMS LIST & ACTIONS ------------------
        JPanel rightCard = UIUtils.createCardPanel();
        rightCard.setLayout(new BorderLayout(12, 12));

        JPanel rightHeader = new JPanel(new BorderLayout());
        rightHeader.setOpaque(false);

        JLabel rightTitle = new JLabel("Current Order Items");
        rightTitle.setFont(AppConstants.FONT_SUBTITLE);
        rightTitle.setForeground(AppConstants.COLOR_TEXT_PRIMARY);

        // DSA Stack Undo Button
        undoBtn = UIUtils.createWarningButton("Undo Last Action (DSA Stack)");
        undoBtn.setToolTipText("LIFO Stack: Pops and reverses your last addition or quantity change");
        undoBtn.setEnabled(false);
        undoBtn.addActionListener(e -> handleUndoAction());

        rightHeader.add(rightTitle, BorderLayout.WEST);
        rightHeader.add(undoBtn, BorderLayout.EAST);
        rightCard.add(rightHeader, BorderLayout.NORTH);

        // Items Table
        String[] cols = {"Item Name", "Price (₹)", "Quantity", "Subtotal (₹)", "Controls"};
        itemsTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        orderItemsTable = new JTable(itemsTableModel);
        UIUtils.styleTable(orderItemsTable);
        orderItemsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollTable = new JScrollPane(orderItemsTable);
        scrollTable.setBorder(BorderFactory.createEmptyBorder());
        rightCard.add(scrollTable, BorderLayout.CENTER);

        // Quantity Modifier Row & Order Subtotal
        JPanel bottomSection = new JPanel(new BorderLayout(10, 10));
        bottomSection.setOpaque(false);

        JPanel qtyButtonsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        qtyButtonsRow.setOpaque(false);

        JButton incBtn = UIUtils.createSecondaryButton("[ + ] Increase Qty");
        JButton decBtn = UIUtils.createSecondaryButton("[ - ] Decrease Qty");
        JButton removeBtn = UIUtils.createDangerButton("Remove Selected");

        incBtn.addActionListener(e -> handleModifyQuantity(1));
        decBtn.addActionListener(e -> handleModifyQuantity(-1));
        removeBtn.addActionListener(e -> handleRemoveSelectedItem());

        qtyButtonsRow.add(incBtn);
        qtyButtonsRow.add(decBtn);
        qtyButtonsRow.add(removeBtn);
        bottomSection.add(qtyButtonsRow, BorderLayout.NORTH);

        // Total & Final Buttons Row
        JPanel summaryRow = new JPanel(new BorderLayout(10, 10));
        summaryRow.setOpaque(false);
        summaryRow.setBorder(new EmptyBorder(10, 0, 0, 0));

        totalAmountLabel = new JLabel("Running Subtotal: ₹0.00");
        totalAmountLabel.setFont(AppConstants.FONT_TITLE);
        totalAmountLabel.setForeground(AppConstants.COLOR_PRIMARY);
        summaryRow.add(totalAmountLabel, BorderLayout.WEST);

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBtns.setOpaque(false);

        JButton saveOrderBtn = UIUtils.createPrimaryButton("Save / Place Order");
        JButton proceedToBillingBtn = UIUtils.createSuccessButton("Proceed to Billing");

        saveOrderBtn.addActionListener(e -> handleSaveOrder());
        proceedToBillingBtn.addActionListener(e -> handleProceedToBilling());

        actionBtns.add(saveOrderBtn);
        actionBtns.add(proceedToBillingBtn);
        summaryRow.add(actionBtns, BorderLayout.EAST);

        bottomSection.add(summaryRow, BorderLayout.SOUTH);
        rightCard.add(bottomSection, BorderLayout.SOUTH);

        centerGrid.add(rightCard);
        add(centerGrid, BorderLayout.CENTER);
    }

    public void reloadDropdowns() {
        try {
            // Load tables
            tableCombo.removeAllItems();
            List<Table> tables = tableService.getAllTables();
            for (Table t : tables) {
                tableCombo.addItem(new TableItem(t));
            }

            // Load menu items
            menuItemCombo.removeAllItems();
            List<MenuItem> menuItems = menuService.getAllMenuItems();
            for (MenuItem m : menuItems) {
                if (m.isAvailable()) {
                    menuItemCombo.addItem(new MenuItemEntry(m));
                }
            }
        } catch (SQLException ex) {
            UIUtils.showError(this, "Failed to load dropdowns: " + ex.getMessage());
        }
    }

    public void startNewOrder() {
        currentOrder = new Order();
        isExistingOrder = false;
        customerNameField.setText("");
        customerPhoneField.setText("");
        statusSelectorCombo.setSelectedItem(OrderStatus.PENDING);
        orderService.getActionStack().clear();
        undoBtn.setEnabled(false);
        reloadDropdowns();
        renderOrderItems();
    }

    public void loadExistingOrder(Order order) {
        if (order == null) return;
        this.currentOrder = order;
        this.isExistingOrder = true;

        reloadDropdowns();

        // Select table
        for (int i = 0; i < tableCombo.getItemCount(); i++) {
            TableItem ti = tableCombo.getItemAt(i);
            if (ti.table.getTableId() == order.getTableId()) {
                tableCombo.setSelectedIndex(i);
                break;
            }
        }

        if (order.getCustomer() != null) {
            customerNameField.setText(order.getCustomer().getName());
            customerPhoneField.setText(order.getCustomer().getPhone());
        } else {
            customerNameField.setText("");
            customerPhoneField.setText("");
        }

        statusSelectorCombo.setSelectedItem(order.getOrderStatus());
        orderService.getActionStack().clear();
        undoBtn.setEnabled(false);
        renderOrderItems();
    }

    public void prepareOrderForTable(int tableId) {
        startNewOrder();
        for (int i = 0; i < tableCombo.getItemCount(); i++) {
            TableItem ti = tableCombo.getItemAt(i);
            if (ti.table.getTableId() == tableId) {
                tableCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void renderOrderItems() {
        itemsTableModel.setRowCount(0);
        for (OrderItem item : currentOrder.getItems()) {
            itemsTableModel.addRow(new Object[]{
                    item.getItemName(),
                    String.format("%.2f", item.getUnitPrice()),
                    item.getQuantity(),
                    String.format("%.2f", item.getSubtotal()),
                    "Active"
            });
        }
        totalAmountLabel.setText(String.format("Running Subtotal: ₹%.2f", currentOrder.calculateTotal()));
        undoBtn.setEnabled(orderService.getActionStack().hasActions());
    }

    private void handleAddItem() {
        MenuItemEntry entry = (MenuItemEntry) menuItemCombo.getSelectedItem();
        if (entry == null) {
            UIUtils.showWarning(this, "Please select a food item.");
            return;
        }

        int qty = (int) quantitySpinner.getValue();
        if (qty <= 0) {
            UIUtils.showError(this, "Quantity must be at least 1.");
            return;
        }

        // Add item using OrderService which pushes onto the DSA Stack
        orderService.addItemWithUndo(currentOrder, entry.item, qty);
        quantitySpinner.setValue(1);
        renderOrderItems();
    }

    private void handleModifyQuantity(int delta) {
        int selectedRow = orderItemsTable.getSelectedRow();
        if (selectedRow == -1) {
            UIUtils.showWarning(this, "Please select an item in the order list first.");
            return;
        }

        OrderItem target = currentOrder.getItems().get(selectedRow);
        int newQty = target.getQuantity() + delta;

        if (newQty <= 0) {
            handleRemoveSelectedItem();
            return;
        }

        orderService.updateQuantityWithUndo(currentOrder, target.getItemId(), newQty);
        renderOrderItems();
    }

    private void handleRemoveSelectedItem() {
        int selectedRow = orderItemsTable.getSelectedRow();
        if (selectedRow == -1) {
            UIUtils.showWarning(this, "Please select an item in the order list to remove.");
            return;
        }

        OrderItem target = currentOrder.getItems().get(selectedRow);
        orderService.removeItemWithUndo(currentOrder, target.getItemId());
        renderOrderItems();
    }

    private void handleUndoAction() {
        boolean undone = orderService.undoLastAction(currentOrder);
        if (undone) {
            renderOrderItems();
            UIUtils.showSuccess(this, "Last order action was successfully undone via DSA Stack.");
        } else {
            UIUtils.showWarning(this, "No previous actions to undo.");
        }
    }

    private boolean handleSaveOrder() {
        TableItem selectedTableItem = (TableItem) tableCombo.getSelectedItem();
        if (selectedTableItem == null) {
            UIUtils.showError(this, "Please select a dining table.");
            return false;
        }

        if (currentOrder.getItems().isEmpty()) {
            UIUtils.showError(this, "Cannot place an empty order. Please add at least one menu item.");
            return false;
        }

        Table table = selectedTableItem.table;

        // If newly creating an order on an already OCCUPIED table, confirm if merging
        if (!isExistingOrder && table.isOccupied()) {
            int proceed = JOptionPane.showConfirmDialog(this,
                    table.getTableNumber() + " is currently OCCUPIED.\n" +
                            "Do you want to add this order to this table?",
                    "Occupied Table Notice", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (proceed != JOptionPane.YES_OPTION) {
                return false;
            }
        }

        String custName = customerNameField.getText().trim();
        String custPhone = customerPhoneField.getText().trim();
        if (!ValidationUtils.isValidPhone(custPhone)) {
            UIUtils.showError(this, "Please enter a valid customer phone number (7-15 digits) or leave it blank.");
            return false;
        }
        OrderStatus chosenStatus = (OrderStatus) statusSelectorCombo.getSelectedItem();

        try {
            if (isExistingOrder) {
                // Update existing order items and status
                orderService.updateOrderItemsInDB(currentOrder.getOrderId(), currentOrder.getItems(), currentOrder.getTotalAmount());
                orderService.updateOrderStatus(currentOrder.getOrderId(), chosenStatus);
                currentOrder.setOrderStatus(chosenStatus);
                orderService.getActionStack().clear();
                renderOrderItems();
                UIUtils.showSuccess(this, "Order #" + currentOrder.getOrderId() + " updated successfully!");
            } else {
                // Create brand new order
                currentOrder.setTableId(table.getTableId());
                currentOrder.setTableNumber(table.getTableNumber());
                currentOrder.setOrderStatus(chosenStatus);

                Order created = orderService.createOrder(
                        table.getTableId(),
                        custName,
                        custPhone,
                        "",
                        currentOrder.getItems(),
                        chosenStatus
                );
                currentOrder.setOrderId(created.getOrderId());
                currentOrder.setCustomerId(created.getCustomerId());
                currentOrder.setCustomer(created.getCustomer());
                currentOrder.setOrderStatus(created.getOrderStatus());
                isExistingOrder = true;
                renderOrderItems();
                UIUtils.showSuccess(this, "Order #" + created.getOrderId() + " created successfully for " + table.getTableNumber() + "!");
            }

            reloadDropdowns();
            for (int i = 0; i < tableCombo.getItemCount(); i++) {
                if (tableCombo.getItemAt(i).table.getTableId() == currentOrder.getTableId()) {
                    tableCombo.setSelectedIndex(i);
                    break;
                }
            }
            return true;

        } catch (SQLException ex) {
            UIUtils.showError(this, "Database error saving order: " + ex.getMessage());
            return false;
        }
    }

    private void handleProceedToBilling() {
        if (currentOrder.getItems().isEmpty()) {
            UIUtils.showError(this, "Please add items to the order first.");
            return;
        }

        if (!isExistingOrder || currentOrder.getOrderId() == 0 || orderService.getActionStack().hasActions()) {
            boolean saved = handleSaveOrder();
            if (!saved) return;
        }

        mainFrame.navigateToBillingForOrder(currentOrder.getOrderId());
    }

    private void showSelectActiveOrderDialog() {
        try {
            List<Order> active = orderService.getActiveOrders();
            if (active.isEmpty()) {
                UIUtils.showWarning(this, "There are currently no active/pending orders.");
                return;
            }

            JComboBox<Order> orderBox = new JComboBox<>(active.toArray(new Order[0]));
            int choice = JOptionPane.showConfirmDialog(this, orderBox, "Select Active Order to Edit", JOptionPane.OK_CANCEL_OPTION);
            if (choice == JOptionPane.OK_OPTION) {
                Order selected = (Order) orderBox.getSelectedItem();
                if (selected != null) {
                    Order full = orderService.getOrderById(selected.getOrderId());
                    loadExistingOrder(full);
                }
            }
        } catch (SQLException ex) {
            UIUtils.showError(this, "Error fetching active orders: " + ex.getMessage());
        }
    }
}

package ui;

import model.Table;
import model.TableStatus;
import service.TableService;
import utils.AppConstants;
import utils.ValidationUtils;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Table Management Screen.
 * Allows restaurant staff to:
 * 1. View visual status cards of all tables (Available vs Occupied).
 * 2. Add new dining tables with capacity and location.
 * 3. Allocate tables to guests (strictly prevents allocating already occupied tables).
 * 4. Release occupied tables.
 * 5. Delete tables.
 */
public class TableManagementPanel extends JPanel {
    private final TableService tableService;
    private final MainFrame mainFrame;

    private JPanel visualGridPanel;
    private JTable tablesTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterCombo;

    public TableManagementPanel(MainFrame mainFrame, TableService tableService) {
        this.mainFrame = mainFrame;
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
        JLabel titleLabel = new JLabel("Table Management");
        titleLabel.setFont(AppConstants.FONT_HEADER_LARGE);
        titleLabel.setForeground(AppConstants.COLOR_TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Monitor seating availability, allocate dining tables, and manage floor layout");
        subtitleLabel.setFont(AppConstants.FONT_REGULAR);
        subtitleLabel.setForeground(AppConstants.COLOR_TEXT_MUTED);

        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);
        headerPanel.add(titleBox, BorderLayout.WEST);

        JPanel actionsBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionsBox.setOpaque(false);

        filterCombo = UIUtils.createStyledComboBox(new String[]{"All Tables", "Available Only", "Occupied Only"});
        filterCombo.addActionListener(e -> loadTableData());
        actionsBox.add(new JLabel("Filter: "));
        actionsBox.add(filterCombo);

        JButton addTableBtn = UIUtils.createPrimaryButton("+ Add Table");
        addTableBtn.addActionListener(e -> showAddTableDialog());
        actionsBox.add(addTableBtn);

        JButton refreshBtn = UIUtils.createSecondaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadTableData());
        actionsBox.add(refreshBtn);

        headerPanel.add(actionsBox, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Center: Split into Visual Floor Plan (Top) and Table Details Grid (Bottom)
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.45);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);

        // Visual Floor Plan Panel
        JPanel visualContainer = UIUtils.createCardPanel();
        visualContainer.setLayout(new BorderLayout(10, 10));

        JLabel visualTitle = new JLabel("Floor Layout & Seating Status");
        visualTitle.setFont(AppConstants.FONT_SUBTITLE);
        visualTitle.setForeground(AppConstants.COLOR_TEXT_PRIMARY);
        visualContainer.add(visualTitle, BorderLayout.NORTH);

        visualGridPanel = new JPanel(new GridLayout(0, 4, 15, 15));
        visualGridPanel.setOpaque(false);

        JScrollPane visualScroll = new JScrollPane(visualGridPanel);
        visualScroll.setBorder(BorderFactory.createEmptyBorder());
        visualScroll.getViewport().setBackground(Color.WHITE);
        visualContainer.add(visualScroll, BorderLayout.CENTER);

        splitPane.setTopComponent(visualContainer);

        // Table List Details Card (Bottom)
        JPanel listCard = UIUtils.createCardPanel();
        listCard.setLayout(new BorderLayout(10, 12));

        JPanel listHeader = new JPanel(new BorderLayout());
        listHeader.setOpaque(false);
        JLabel listTitle = new JLabel("All Registered Dining Tables");
        listTitle.setFont(AppConstants.FONT_SUBTITLE);
        listTitle.setForeground(AppConstants.COLOR_TEXT_PRIMARY);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);

        JButton allocateBtn = UIUtils.createSuccessButton("Allocate Selected Table");
        JButton releaseBtn = UIUtils.createWarningButton("Release Selected Table");
        JButton createOrderBtn = UIUtils.createPrimaryButton("Create Order for Table");
        JButton deleteBtn = UIUtils.createDangerButton("Delete Table");

        allocateBtn.addActionListener(e -> handleAllocateSelected());
        releaseBtn.addActionListener(e -> handleReleaseSelected());
        createOrderBtn.addActionListener(e -> handleCreateOrderForSelected());
        deleteBtn.addActionListener(e -> handleDeleteSelected());

        btnRow.add(allocateBtn);
        btnRow.add(releaseBtn);
        btnRow.add(createOrderBtn);
        btnRow.add(deleteBtn);

        listHeader.add(listTitle, BorderLayout.WEST);
        listHeader.add(btnRow, BorderLayout.EAST);
        listCard.add(listHeader, BorderLayout.NORTH);

        String[] cols = {"Table ID", "Table Number", "Capacity (Seats)", "Location / Section", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tablesTable = new JTable(tableModel);
        UIUtils.styleTable(tablesTable);
        tablesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane tableScroll = new JScrollPane(tablesTable);
        tableScroll.setBorder(BorderFactory.createEmptyBorder());
        listCard.add(tableScroll, BorderLayout.CENTER);

        splitPane.setBottomComponent(listCard);
        add(splitPane, BorderLayout.CENTER);
    }

    public void loadTableData() {
        try {
            List<Table> tables = tableService.getAllTables();
            String filter = (String) filterCombo.getSelectedItem();

            tableModel.setRowCount(0);
            visualGridPanel.removeAll();

            for (Table t : tables) {
                boolean match = true;
                if ("Available Only".equals(filter) && !t.isAvailable()) match = false;
                if ("Occupied Only".equals(filter) && !t.isOccupied()) match = false;

                if (match) {
                    tableModel.addRow(new Object[]{
                            t.getTableId(),
                            t.getTableNumber(),
                            t.getSeatingCapacity() + " Seats",
                            t.getLocation(),
                            t.getStatus()
                    });
                }

                // Add visual table card
                visualGridPanel.add(createVisualTableCard(t));
            }

            visualGridPanel.revalidate();
            visualGridPanel.repaint();

        } catch (SQLException ex) {
            UIUtils.showError(this, "Failed to load tables: " + ex.getMessage());
        }
    }

    private JPanel createVisualTableCard(Table t) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setPreferredSize(new Dimension(160, 110));
        card.setBackground(Color.WHITE);

        Color statusColor = t.isAvailable() ? AppConstants.COLOR_SUCCESS : AppConstants.COLOR_DANGER;
        card.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, statusColor),
                new CompoundBorder(
                        new LineBorder(AppConstants.COLOR_CARD_BORDER, 1, true),
                        new EmptyBorder(10, 12, 10, 12)
                )
        ));

        JLabel nameLabel = new JLabel(t.getTableNumber());
        nameLabel.setFont(AppConstants.FONT_TITLE);
        nameLabel.setForeground(AppConstants.COLOR_TEXT_PRIMARY);

        JLabel infoLabel = new JLabel(t.getSeatingCapacity() + " Seats | " + t.getLocation());
        infoLabel.setFont(AppConstants.FONT_SMALL);
        infoLabel.setForeground(AppConstants.COLOR_TEXT_MUTED);

        JLabel statusBadge = new JLabel(t.getStatus().name());
        statusBadge.setFont(AppConstants.FONT_REGULAR_BOLD);
        statusBadge.setForeground(statusColor);

        card.add(nameLabel, BorderLayout.NORTH);
        card.add(infoLabel, BorderLayout.CENTER);
        card.add(statusBadge, BorderLayout.SOUTH);

        return card;
    }

    private void showAddTableDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Restaurant Table", true);
        dialog.setSize(420, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(15, 15));
        dialog.getContentPane().setBackground(AppConstants.COLOR_BACKGROUND);

        JPanel form = new JPanel(new GridLayout(3, 2, 12, 16));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(20, 25, 10, 25));

        JTextField numField = UIUtils.createStyledTextField(15);
        JTextField capField = UIUtils.createStyledTextField(15);
        JComboBox<String> locCombo = UIUtils.createStyledComboBox(new String[]{
                "Main Dining", "Window Area", "Family Section", "Terrace / Balcony", "VIP Lounge", "Outdoor Patio"
        });

        form.add(new JLabel("Table Name / Number:"));
        form.add(numField);
        form.add(new JLabel("Seating Capacity:"));
        form.add(capField);
        form.add(new JLabel("Floor Location:"));
        form.add(locCombo);

        dialog.add(form, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 15));
        btnRow.setBackground(Color.WHITE);

        JButton saveBtn = UIUtils.createPrimaryButton("Save Table");
        JButton cancelBtn = UIUtils.createSecondaryButton("Cancel");

        saveBtn.addActionListener(e -> {
            String num = numField.getText().trim();
            String capStr = capField.getText().trim();
            String loc = (String) locCombo.getSelectedItem();

            if (!ValidationUtils.isNotEmpty(num)) {
                UIUtils.showError(dialog, "Table number cannot be blank.");
                return;
            }
            if (!ValidationUtils.isValidPositiveInteger(capStr)) {
                UIUtils.showError(dialog, "Please enter a valid positive seating capacity (e.g. 2, 4, 6).");
                return;
            }

            int cap = Integer.parseInt(capStr);
            try {
                tableService.addTable(num, cap, loc);
                UIUtils.showSuccess(this, "Table '" + num + "' added successfully!");
                dialog.dispose();
                loadTableData();
            } catch (Exception ex) {
                UIUtils.showError(dialog, "Error adding table: " + ex.getMessage());
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);
        dialog.add(btnRow, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void handleAllocateSelected() {
        int selectedRow = tablesTable.getSelectedRow();
        if (selectedRow == -1) {
            UIUtils.showWarning(this, "Please select a table from the list to allocate.");
            return;
        }

        int tableId = (int) tableModel.getValueAt(selectedRow, 0);
        String tableNum = (String) tableModel.getValueAt(selectedRow, 1);
        TableStatus status = (TableStatus) tableModel.getValueAt(selectedRow, 4);

        // Crucial validation requirement: Prevent allocation of already occupied tables
        if (status == TableStatus.OCCUPIED) {
            UIUtils.showError(this, "Allocation Denied: " + tableNum + " is ALREADY OCCUPIED.\n" +
                    "Please choose an available table or release this table first.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Do you want to allocate " + tableNum + " to incoming guests?\n" +
                        "This will mark the table as OCCUPIED.",
                "Confirm Table Allocation", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                tableService.allocateTable(tableId);
                UIUtils.showSuccess(this, tableNum + " has been successfully allocated!");
                loadTableData();
            } catch (Exception ex) {
                UIUtils.showError(this, "Allocation error: " + ex.getMessage());
            }
        }
    }

    private void handleReleaseSelected() {
        int selectedRow = tablesTable.getSelectedRow();
        if (selectedRow == -1) {
            UIUtils.showWarning(this, "Please select a table from the list to release.");
            return;
        }

        int tableId = (int) tableModel.getValueAt(selectedRow, 0);
        String tableNum = (String) tableModel.getValueAt(selectedRow, 1);
        TableStatus status = (TableStatus) tableModel.getValueAt(selectedRow, 4);

        if (status == TableStatus.AVAILABLE) {
            UIUtils.showWarning(this, tableNum + " is already AVAILABLE.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to release " + tableNum + " and mark it as AVAILABLE?\n" +
                        "(Note: Tables are also released automatically when orders are paid in full).",
                "Confirm Table Release", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                tableService.releaseTable(tableId);
                UIUtils.showSuccess(this, tableNum + " is now marked as AVAILABLE.");
                loadTableData();
            } catch (Exception ex) {
                UIUtils.showError(this, "Failed to release table: " + ex.getMessage());
            }
        }
    }

    private void handleCreateOrderForSelected() {
        int selectedRow = tablesTable.getSelectedRow();
        if (selectedRow == -1) {
            UIUtils.showWarning(this, "Please select a table to start an order.");
            return;
        }
        int tableId = (int) tableModel.getValueAt(selectedRow, 0);
        mainFrame.navigateToOrderForTable(tableId);
    }

    private void handleDeleteSelected() {
        int selectedRow = tablesTable.getSelectedRow();
        if (selectedRow == -1) {
            UIUtils.showWarning(this, "Please select a table to delete.");
            return;
        }

        int tableId = (int) tableModel.getValueAt(selectedRow, 0);
        String tableNum = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete " + tableNum + "?\nThis action cannot be undone.",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                tableService.deleteTable(tableId);
                UIUtils.showSuccess(this, tableNum + " deleted successfully.");
                loadTableData();
            } catch (Exception ex) {
                UIUtils.showError(this, "Could not delete table: " + ex.getMessage());
            }
        }
    }
}

package ui;

import model.MenuItem;
import service.MenuService;
import utils.AppConstants;
import utils.MenuSorter;
import utils.ValidationUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Menu Management Screen.
 * Demonstrates:
 * 1. CRUD operations for food & beverage items.
 * 2. DSA Integration - Sorting menu items by price (using custom Merge Sort)
 *    and real-time substring / binary search.
 * 3. Input validation against negative prices and empty names.
 */
public class MenuManagementPanel extends JPanel {
    private final MenuService menuService;
    private final MainFrame mainFrame;

    private JTable menuTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> categoryFilterCombo;
    private JComboBox<String> sortCombo;
    private boolean isPopulatingCategories = false;

    public MenuManagementPanel(MainFrame mainFrame, MenuService menuService) {
        this.mainFrame = mainFrame;
        this.menuService = menuService;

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
        JLabel titleLabel = new JLabel("Menu & Food Catalog Management");
        titleLabel.setFont(AppConstants.FONT_HEADER_LARGE);
        titleLabel.setForeground(AppConstants.COLOR_TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Add, edit, organize and price food dishes, starters, beverages and desserts");
        subtitleLabel.setFont(AppConstants.FONT_REGULAR);
        subtitleLabel.setForeground(AppConstants.COLOR_TEXT_MUTED);

        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);
        headerPanel.add(titleBox, BorderLayout.WEST);

        JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        topActions.setOpaque(false);

        JButton addItemBtn = UIUtils.createPrimaryButton("+ Add Menu Item");
        addItemBtn.addActionListener(e -> showAddEditDialog(null));
        topActions.add(addItemBtn);

        JButton refreshBtn = UIUtils.createSecondaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadMenuData());
        topActions.add(refreshBtn);

        headerPanel.add(topActions, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Center Content Card
        JPanel card = UIUtils.createCardPanel();
        card.setLayout(new BorderLayout(15, 15));

        // Filter & Search Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        toolbar.setOpaque(false);

        searchField = UIUtils.createStyledTextField(18);
        searchField.setToolTipText("Search by dish name or category");
        JButton searchBtn = UIUtils.createPrimaryButton("Search");
        searchBtn.addActionListener(e -> handleSearch());

        categoryFilterCombo = UIUtils.createStyledComboBox(new String[]{"All Categories"});
        categoryFilterCombo.addActionListener(e -> {
            if (!isPopulatingCategories) {
                handleCategoryFilter();
            }
        });

        // DSA Sorting Dropdown (Calls Merge Sort)
        sortCombo = UIUtils.createStyledComboBox(new String[]{
                "Default Order",
                "Price: Low to High (Merge Sort)",
                "Price: High to Low (Merge Sort)",
                "Name: A to Z"
        });
        sortCombo.addActionListener(e -> handleSort());

        toolbar.add(new JLabel("Search:"));
        toolbar.add(searchField);
        toolbar.add(searchBtn);
        toolbar.add(new JLabel("  Category:"));
        toolbar.add(categoryFilterCombo);
        toolbar.add(new JLabel("  Sort (DSA):"));
        toolbar.add(sortCombo);

        card.add(toolbar, BorderLayout.NORTH);

        // Menu Items Table
        String[] cols = {"Item ID", "Dish Name", "Category", "Price (₹)", "Description", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        menuTable = new JTable(tableModel);
        UIUtils.styleTable(menuTable);
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(menuTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        card.add(scrollPane, BorderLayout.CENTER);

        // Bottom Table Controls
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        bottomBar.setOpaque(false);

        JButton editBtn = UIUtils.createWarningButton("Edit Selected Item");
        JButton deleteBtn = UIUtils.createDangerButton("Delete Selected Item");

        editBtn.addActionListener(e -> handleEditSelected());
        deleteBtn.addActionListener(e -> handleDeleteSelected());

        bottomBar.add(editBtn);
        bottomBar.add(deleteBtn);
        card.add(bottomBar, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    public void loadMenuData() {
        isPopulatingCategories = true;
        try {
            // Populate category filter
            List<String> categories = menuService.getAllCategories();
            String currentSelected = (String) categoryFilterCombo.getSelectedItem();
            categoryFilterCombo.removeAllItems();
            categoryFilterCombo.addItem("All Categories");
            for (String cat : categories) {
                categoryFilterCombo.addItem(cat);
            }
            if (currentSelected != null) {
                categoryFilterCombo.setSelectedItem(currentSelected);
            }
        } catch (SQLException ex) {
            UIUtils.showError(this, "Failed to load menu: " + ex.getMessage());
            return;
        } finally {
            isPopulatingCategories = false;
        }
        handleCategoryFilter();
    }

    private void renderTableData(List<MenuItem> items) {
        tableModel.setRowCount(0);
        for (MenuItem item : items) {
            tableModel.addRow(new Object[]{
                    item.getItemId(),
                    item.getName(),
                    item.getCategory(),
                    String.format("%.2f", item.getPrice()),
                    item.getDescription(),
                    item.isAvailable() ? "Available" : "Unavailable"
            });
        }
    }

    private void handleSearch() {
        String query = searchField.getText().trim();
        try {
            List<MenuItem> results = menuService.searchMenuItems(query);
            renderTableData(results);
        } catch (SQLException ex) {
            UIUtils.showError(this, "Search failed: " + ex.getMessage());
        }
    }

    private void handleCategoryFilter() {
        String selected = (String) categoryFilterCombo.getSelectedItem();
        if (selected == null || "All Categories".equals(selected)) {
            try {
                renderTableData(menuService.getAllMenuItems());
            } catch (SQLException ignored) {}
            return;
        }

        try {
            List<MenuItem> filtered = menuService.getMenuItemsByCategory(selected);
            renderTableData(filtered);
        } catch (SQLException ex) {
            UIUtils.showError(this, "Filtering failed: " + ex.getMessage());
        }
    }

    private void handleSort() {
        int index = sortCombo.getSelectedIndex();
        MenuSorter.SortField sortField = null;

        if (index == 1) {
            sortField = MenuSorter.SortField.PRICE_ASC;
        } else if (index == 2) {
            sortField = MenuSorter.SortField.PRICE_DESC;
        } else if (index == 3) {
            sortField = MenuSorter.SortField.NAME_ASC;
        }

        try {
            if (sortField == null) {
                renderTableData(menuService.getAllMenuItems());
            } else {
                List<MenuItem> sorted = menuService.getMenuItemsSorted(sortField);
                renderTableData(sorted);
            }
        } catch (SQLException ex) {
            UIUtils.showError(this, "Sorting failed: " + ex.getMessage());
        }
    }

    private void showAddEditDialog(MenuItem itemToEdit) {
        boolean isEdit = (itemToEdit != null);
        String title = isEdit ? "Edit Menu Item #" + itemToEdit.getItemId() : "Add New Menu Item";

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        dialog.setSize(480, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(15, 15));
        dialog.getContentPane().setBackground(AppConstants.COLOR_BACKGROUND);

        JPanel form = new JPanel(new GridLayout(5, 2, 12, 14));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(20, 25, 10, 25));

        JTextField nameField = UIUtils.createStyledTextField(18);
        JComboBox<String> catCombo = UIUtils.createStyledComboBox(new String[]{
                "Starters", "Main Course", "Breads & Rice", "Beverages", "Desserts", "Snacks"
        });
        catCombo.setEditable(true); // Allow custom category
        JTextField priceField = UIUtils.createStyledTextField(10);
        JTextField descField = UIUtils.createStyledTextField(20);
        JCheckBox availBox = new JCheckBox("Item is Available for Ordering", true);
        availBox.setOpaque(false);

        if (isEdit) {
            nameField.setText(itemToEdit.getName());
            catCombo.setSelectedItem(itemToEdit.getCategory());
            priceField.setText(String.valueOf(itemToEdit.getPrice()));
            descField.setText(itemToEdit.getDescription());
            availBox.setSelected(itemToEdit.isAvailable());
        }

        form.add(new JLabel("Dish / Item Name: *"));
        form.add(nameField);
        form.add(new JLabel("Category: *"));
        form.add(catCombo);
        form.add(new JLabel("Price (₹): *"));
        form.add(priceField);
        form.add(new JLabel("Description:"));
        form.add(descField);
        form.add(new JLabel("Availability:"));
        form.add(availBox);

        dialog.add(form, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 15));
        btnRow.setBackground(Color.WHITE);

        JButton saveBtn = UIUtils.createPrimaryButton(isEdit ? "Update Item" : "Save Item");
        JButton cancelBtn = UIUtils.createSecondaryButton("Cancel");

        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String cat = catCombo.getSelectedItem() != null ? catCombo.getSelectedItem().toString().trim() : "";
            String priceStr = priceField.getText().trim();
            String desc = descField.getText().trim();
            boolean isAvail = availBox.isSelected();

            // Form validations
            if (!ValidationUtils.isNotEmpty(name)) {
                UIUtils.showError(dialog, "Item name cannot be empty.");
                return;
            }
            if (!ValidationUtils.isNotEmpty(cat)) {
                UIUtils.showError(dialog, "Please select or type a category.");
                return;
            }
            if (!ValidationUtils.isValidNonNegativeDouble(priceStr)) {
                UIUtils.showError(dialog, "Please enter a valid non-negative price (e.g. 150.00). Negative prices are not allowed.");
                return;
            }

            double price = Double.parseDouble(priceStr);

            try {
                if (isEdit) {
                    menuService.updateMenuItem(itemToEdit.getItemId(), name, cat, price, desc, isAvail);
                    UIUtils.showSuccess(this, "Item updated successfully!");
                } else {
                    menuService.addMenuItem(name, cat, price, desc, isAvail);
                    UIUtils.showSuccess(this, "New menu item added successfully!");
                }
                dialog.dispose();
                loadMenuData();
            } catch (Exception ex) {
                UIUtils.showError(dialog, "Error saving menu item: " + ex.getMessage());
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);
        dialog.add(btnRow, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void handleEditSelected() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow == -1) {
            UIUtils.showWarning(this, "Please select a menu item to edit.");
            return;
        }

        int itemId = (int) tableModel.getValueAt(selectedRow, 0);
        try {
            MenuItem item = menuService.getCachedItemById(itemId);
            if (item == null) {
                // fallback to DB search
                List<MenuItem> all = menuService.getAllMenuItems();
                for (MenuItem m : all) {
                    if (m.getItemId() == itemId) {
                        item = m;
                        break;
                    }
                }
            }
            if (item != null) {
                showAddEditDialog(item);
            }
        } catch (SQLException ex) {
            UIUtils.showError(this, "Could not fetch item: " + ex.getMessage());
        }
    }

    private void handleDeleteSelected() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow == -1) {
            UIUtils.showWarning(this, "Please select a menu item to delete.");
            return;
        }

        int itemId = (int) tableModel.getValueAt(selectedRow, 0);
        String itemName = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete '" + itemName + "' from the menu?",
                "Confirm Item Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                menuService.deleteMenuItem(itemId);
                UIUtils.showSuccess(this, "Menu item '" + itemName + "' deleted successfully.");
                loadMenuData();
            } catch (SQLException ex) {
                UIUtils.showError(this, "Cannot delete item: " + ex.getMessage());
            }
        }
    }
}

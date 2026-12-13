package service;

import dao.MenuItemDAO;
import model.MenuItem;
import utils.MenuSearcher;
import utils.MenuSorter;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service managing restaurant Menu Items.
 * Demonstrates:
 * 1. DSA - Uses HashMap for O(1) in-memory item lookup and caching.
 * 2. DSA - Integrates Merge Sort (MenuSorter) and Binary Search (MenuSearcher).
 */
public class MenuService {
    private final MenuItemDAO menuItemDAO;

    // DSA Requirement: HashMap for efficient item lookup by ID
    private final Map<Integer, MenuItem> itemCache = new HashMap<>();

    public MenuService() {
        this.menuItemDAO = new MenuItemDAO();
    }

    public MenuService(MenuItemDAO menuItemDAO) {
        this.menuItemDAO = menuItemDAO;
    }

    /**
     * Refreshes the in-memory HashMap cache from the database.
     */
    public void refreshCache() throws SQLException {
        itemCache.clear();
        List<MenuItem> items = menuItemDAO.getAllMenuItems();
        for (MenuItem item : items) {
            itemCache.put(item.getItemId(), item);
        }
    }

    /**
     * O(1) efficient lookup of MenuItem from HashMap cache.
     */
    public MenuItem getCachedItemById(int itemId) {
        return itemCache.get(itemId);
    }

    public boolean addMenuItem(String name, String category, double price, String description, boolean isAvailable) throws SQLException {
        if (price < 0) {
            throw new IllegalArgumentException("Item price cannot be negative.");
        }
        MenuItem item = new MenuItem(name, category, price, description, isAvailable);
        boolean success = menuItemDAO.addMenuItem(item);
        if (success) {
            itemCache.put(item.getItemId(), item);
        }
        return success;
    }

    public boolean updateMenuItem(int itemId, String name, String category, double price, String description, boolean isAvailable) throws SQLException {
        if (price < 0) {
            throw new IllegalArgumentException("Item price cannot be negative.");
        }
        MenuItem item = new MenuItem(itemId, name, category, price, description, isAvailable);
        boolean success = menuItemDAO.updateMenuItem(item);
        if (success) {
            itemCache.put(item.getItemId(), item);
        }
        return success;
    }

    public boolean deleteMenuItem(int itemId) throws SQLException {
        boolean success = menuItemDAO.deleteMenuItem(itemId);
        if (success) {
            itemCache.remove(itemId);
        }
        return success;
    }

    public List<MenuItem> getAllMenuItems() throws SQLException {
        List<MenuItem> items = menuItemDAO.getAllMenuItems();
        // Update cache
        for (MenuItem item : items) {
            itemCache.put(item.getItemId(), item);
        }
        return items;
    }

    public List<MenuItem> getMenuItemsSorted(MenuSorter.SortField sortField) throws SQLException {
        List<MenuItem> items = getAllMenuItems();
        return MenuSorter.sort(items, sortField);
    }

    public List<MenuItem> searchMenuItems(String query) throws SQLException {
        List<MenuItem> all = getAllMenuItems();
        return MenuSearcher.searchByKeyword(all, query);
    }

    public List<MenuItem> getMenuItemsByCategory(String category) throws SQLException {
        return menuItemDAO.getMenuItemsByCategory(category);
    }

    public List<String> getAllCategories() throws SQLException {
        return menuItemDAO.getAllCategories();
    }

    public int getTotalMenuItemsCount() throws SQLException {
        return menuItemDAO.countMenuItems();
    }
}

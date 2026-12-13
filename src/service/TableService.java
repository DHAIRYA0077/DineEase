package service;

import dao.TableDAO;
import model.Table;
import model.TableStatus;

import java.sql.SQLException;
import java.util.List;

/**
 * Service handling Table operations and business rules.
 * Enforces business constraints such as preventing allocation of already occupied tables.
 */
public class TableService {
    private final TableDAO tableDAO;

    public TableService() {
        this.tableDAO = new TableDAO();
    }

    public TableService(TableDAO tableDAO) {
        this.tableDAO = tableDAO;
    }

    public boolean addTable(String tableNumber, int capacity, String location) throws SQLException {
        // Validate duplicate table number
        Table existing = tableDAO.getTableByNumber(tableNumber);
        if (existing != null) {
            throw new IllegalArgumentException("A table with number '" + tableNumber + "' already exists.");
        }
        Table newTable = new Table(tableNumber, capacity, location);
        return tableDAO.addTable(newTable);
    }

    public boolean updateTable(int tableId, String tableNumber, int capacity, String location) throws SQLException {
        Table existing = tableDAO.getTableByNumber(tableNumber);
        if (existing != null && existing.getTableId() != tableId) {
            throw new IllegalArgumentException("Another table with number '" + tableNumber + "' already exists.");
        }
        Table current = tableDAO.getTableById(tableId);
        TableStatus status = current != null ? current.getStatus() : TableStatus.AVAILABLE;
        Table table = new Table(tableId, tableNumber, capacity, status, location);
        return tableDAO.updateTable(table);
    }

    public boolean deleteTable(int tableId) throws SQLException {
        Table table = tableDAO.getTableById(tableId);
        if (table != null && table.isOccupied()) {
            throw new IllegalStateException("Cannot delete table " + table.getTableNumber() + " while it is OCCUPIED.");
        }
        return tableDAO.deleteTable(tableId);
    }

    /**
     * Allocates a table to customers.
     * Business Rule: Prevents allocation of an already occupied table.
     */
    public boolean allocateTable(int tableId) throws SQLException {
        Table table = tableDAO.getTableById(tableId);
        if (table == null) {
            throw new IllegalArgumentException("Table not found (ID: " + tableId + ").");
        }
        if (table.isOccupied()) {
            throw new IllegalStateException("Table " + table.getTableNumber() + " is already OCCUPIED! Cannot allocate.");
        }
        return tableDAO.updateTableStatus(tableId, TableStatus.OCCUPIED);
    }

    /**
     * Releases an occupied table back to AVAILABLE status.
     */
    public boolean releaseTable(int tableId) throws SQLException {
        return tableDAO.updateTableStatus(tableId, TableStatus.AVAILABLE);
    }

    public List<Table> getAllTables() throws SQLException {
        return tableDAO.getAllTables();
    }

    public List<Table> getAvailableTables() throws SQLException {
        return tableDAO.getAvailableTables();
    }

    public Table getTableById(int tableId) throws SQLException {
        return tableDAO.getTableById(tableId);
    }

    public int getTotalTablesCount() throws SQLException {
        return tableDAO.countTotalTables();
    }

    public int getAvailableTablesCount() throws SQLException {
        return tableDAO.countAvailableTables();
    }

    public int getOccupiedTablesCount() throws SQLException {
        return tableDAO.countOccupiedTables();
    }
}

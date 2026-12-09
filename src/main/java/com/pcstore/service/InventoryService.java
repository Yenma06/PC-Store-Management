package com.pcstore.service;

import com.pcstore.dao.InventoryDAO;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** M4 owns inventory rules. Avoid claiming an audit ledger: the official schema has no stock_transactions table. */
public class InventoryService {
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    public List<Map<String, Object>> listByStore(long storeId) throws SQLException { return inventoryDAO.findByStore(storeId); }
    public List<Map<String, Object>> lowStock(long storeId) throws SQLException { return inventoryDAO.findLowStock(storeId); }
}

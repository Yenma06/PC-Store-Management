package com.pcstore.service;

import com.pcstore.dao.InventoryDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * M4 owns every inventory read/write rule.
 * Sales transactions may pass their current JDBC connection so stock reservation
 * stays in the same transaction as the order and order items.
 */
public class InventoryService {
    private final InventoryDAO inventoryDAO = new InventoryDAO();

    public List<Map<String, Object>> listByStore(long storeId) throws SQLException {
        return inventoryDAO.findByStore(storeId);
    }

    public List<Map<String, Object>> lowStock(long storeId) throws SQLException {
        return inventoryDAO.findLowStock(storeId);
    }

    /** Read-only availability for one product at the selected store. */
    public int availableQuantity(long storeId, long productId) throws SQLException {
        return inventoryDAO.findQuantity(storeId, productId);
    }

    /**
     * Returns the current quantity while locking the row for the caller's transaction.
     * The caller must commit or roll back the connection.
     */
    public int lockAndReadQuantity(Connection connection, long storeId, long productId) throws SQLException {
        if (connection == null) throw new IllegalArgumentException("Connection không được null.");
        String sql = "SELECT quantity FROM dbo.inventory WITH (UPDLOCK, HOLDLOCK, ROWLOCK) "
                + "WHERE store_id=? AND product_id=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, storeId);
            statement.setLong(2, productId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("Sản phẩm chưa có dòng tồn kho tại cửa hàng (product_id="
                            + productId + ", store_id=" + storeId + ").");
                }
                return result.getInt("quantity");
            }
        }
    }

    /**
     * Reserves/decrements stock inside the transaction owned by M3.
     * M3 calls this method; M3 must not write SQL against dbo.inventory.
     */
    public void decrementForSale(Connection connection, long storeId, long productId, int quantity)
            throws SQLException {
        if (quantity <= 0) throw new IllegalArgumentException("Số lượng xuất kho phải lớn hơn 0.");
        int available = lockAndReadQuantity(connection, storeId, productId);
        if (available < quantity) {
            throw new SQLException("Không đủ tồn kho cho product_id=" + productId
                    + ". Hiện có " + available + ", cần " + quantity + ".");
        }

        String sql = "UPDATE dbo.inventory SET quantity=quantity-?, updated_at=SYSDATETIME() "
                + "WHERE store_id=? AND product_id=? AND quantity>=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setLong(2, storeId);
            statement.setLong(3, productId);
            statement.setInt(4, quantity);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Tồn kho đã thay đổi trong lúc xử lý đơn; vui lòng tải lại giỏ hàng.");
            }
        }
    }

    /**
     * Gives stock back when M3 cancels an order, inside M3's transaction.
     * M3 guarantees that one order is cancelled only once.
     */
    public void restoreForCancel(Connection connection, long storeId, long productId, int quantity)
            throws SQLException {
        if (quantity <= 0) throw new IllegalArgumentException("Số lượng hoàn kho phải lớn hơn 0.");
        lockAndReadQuantity(connection, storeId, productId);
        String sql = "UPDATE dbo.inventory SET quantity=quantity+?, updated_at=SYSDATETIME() "
                + "WHERE store_id=? AND product_id=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setLong(2, storeId);
            statement.setLong(3, productId);
            statement.executeUpdate();
        }
    }
}

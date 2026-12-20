package dao;

import model.InventoryItem;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO {

    public List<InventoryItem> getAllInventoryItems() throws SQLException {
        String sql = "SELECT inventory_id, ingredient_name, stock_quantity, unit_of_measure, reorder_level FROM inventory ORDER BY inventory_id";
        List<InventoryItem> list = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(new InventoryItem(
                        rs.getInt("inventory_id"),
                        rs.getString("ingredient_name"),
                        rs.getBigDecimal("stock_quantity"),
                        rs.getString("unit_of_measure"),
                        rs.getBigDecimal("reorder_level")
                ));
            }
        }
        return list;
    }

    public List<InventoryItem> getLowStockItems() throws SQLException {
        String sql = "SELECT inventory_id, ingredient_name, stock_quantity, unit_of_measure, reorder_level FROM inventory WHERE stock_quantity <= reorder_level ORDER BY inventory_id";
        List<InventoryItem> list = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(new InventoryItem(
                        rs.getInt("inventory_id"),
                        rs.getString("ingredient_name"),
                        rs.getBigDecimal("stock_quantity"),
                        rs.getString("unit_of_measure"),
                        rs.getBigDecimal("reorder_level")
                ));
            }
        }
        return list;
    }

    public boolean addStock(int inventoryId, BigDecimal quantityToAdd) throws SQLException {
        String sql = "UPDATE inventory SET stock_quantity = stock_quantity + ? WHERE inventory_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBigDecimal(1, quantityToAdd);
            stmt.setInt(2, inventoryId);
            return stmt.executeUpdate() > 0;
        }
    }

    boolean deductStock(Connection conn, int inventoryId, BigDecimal quantityUsed) throws SQLException {
        String sql = "UPDATE inventory SET stock_quantity = stock_quantity - ? WHERE inventory_id = ? AND stock_quantity >= ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, quantityUsed);
            stmt.setInt(2, inventoryId);
            stmt.setBigDecimal(3, quantityUsed);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean addInventoryItem(String ingredientName, BigDecimal stockQuantity,
                                    String unitOfMeasure, BigDecimal reorderLevel) throws SQLException {
        String sql = "INSERT INTO inventory (ingredient_name, stock_quantity, unit_of_measure, reorder_level) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, ingredientName.trim());
            stmt.setBigDecimal(2, stockQuantity);
            stmt.setString(3, unitOfMeasure.trim());
            stmt.setBigDecimal(4, reorderLevel);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateInventoryItem(int inventoryId, String ingredientName, BigDecimal stockQuantity,
                                       String unitOfMeasure, BigDecimal reorderLevel) throws SQLException {
        String sql = "UPDATE inventory SET ingredient_name = ?, stock_quantity = ?, unit_of_measure = ?, reorder_level = ? WHERE inventory_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, ingredientName.trim());
            stmt.setBigDecimal(2, stockQuantity);
            stmt.setString(3, unitOfMeasure.trim());
            stmt.setBigDecimal(4, reorderLevel);
            stmt.setInt(5, inventoryId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteInventoryItem(int inventoryId) throws SQLException {
        String sql = "DELETE FROM inventory WHERE inventory_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, inventoryId);
            return stmt.executeUpdate() > 0;
        }
    }
}
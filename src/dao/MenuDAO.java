package dao;

import model.MenuItem;
import model.RecipeIngredient;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MenuDAO {

    public List<MenuItem> getAllMenuItems() throws SQLException {
        String sql = "SELECT item_id, category_id, ingredient_id, item_name, price, is_available FROM menu_items ORDER BY item_id";
        List<MenuItem> items = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int rawIngredientId = rs.getInt("ingredient_id");
                Integer ingredientId = rs.wasNull() ? null : rawIngredientId;

                MenuItem item = new MenuItem(
                        rs.getInt("item_id"),
                        rs.getInt("category_id"),
                        ingredientId,
                        rs.getString("item_name"),
                        rs.getBigDecimal("price"),
                        rs.getBoolean("is_available")
                );
                items.add(item);
            }
        }
        return items;
    }

    public boolean updateMenuItem(MenuItem item) throws SQLException {
        String sql = "UPDATE menu_items SET category_id = ?, ingredient_id = ?, item_name = ?, price = ?, is_available = ? WHERE item_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, item.getCategoryId());
            if (item.getIngredientId() != null) {
                stmt.setInt(2, item.getIngredientId());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            stmt.setString(3, item.getItemName().trim());
            stmt.setBigDecimal(4, item.getPrice());
            stmt.setBoolean(5, item.isAvailable());
            stmt.setInt(6, item.getItemId());

            return stmt.executeUpdate() > 0;
        }
    }

    public List<RecipeIngredient> getRecipeForMenuItem(int itemId) throws SQLException {
        String sql = """
            SELECT r.inventory_id, i.ingredient_name, i.unit_of_measure, r.quantity_required
            FROM menu_item_ingredients r
            JOIN inventory i ON r.inventory_id = i.inventory_id
            WHERE r.item_id = ?
            ORDER BY i.ingredient_name
            """;
        List<RecipeIngredient> list = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, itemId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new RecipeIngredient(
                            rs.getInt("inventory_id"),
                            rs.getString("ingredient_name"),
                            rs.getString("unit_of_measure"),
                            rs.getBigDecimal("quantity_required")
                    ));
                }
            }
        }
        return list;
    }

    public void saveRecipeForMenuItem(int itemId, List<RecipeIngredient> recipeItems) throws SQLException {
        String deleteSql = "DELETE FROM menu_item_ingredients WHERE item_id = ?";
        String insertSql = "INSERT INTO menu_item_ingredients (item_id, inventory_id, quantity_required) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement delStmt = conn.prepareStatement(deleteSql)) {
                delStmt.setInt(1, itemId);
                delStmt.executeUpdate();
            }

            if (recipeItems != null && !recipeItems.isEmpty()) {
                try (PreparedStatement insStmt = conn.prepareStatement(insertSql)) {
                    for (RecipeIngredient row : recipeItems) {
                        if (row.getQuantityRequired() == null || row.getQuantityRequired().compareTo(BigDecimal.ZERO) <= 0) {
                            throw new SQLException("Invalid recipe quantity for inventory ID: " + row.getInventoryId());
                        }
                        insStmt.setInt(1, itemId);
                        insStmt.setInt(2, row.getInventoryId());
                        insStmt.setBigDecimal(3, row.getQuantityRequired());
                        insStmt.addBatch();
                    }
                    insStmt.executeBatch();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }
    }

    public int addMenuItemAndReturnId(MenuItem item) throws SQLException {
        String sql = "INSERT INTO menu_items (category_id, ingredient_id, item_name, price, is_available) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, item.getCategoryId());
            if (item.getIngredientId() != null) {
                stmt.setInt(2, item.getIngredientId());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            stmt.setString(3, item.getItemName().trim());
            stmt.setBigDecimal(4, item.getPrice());
            stmt.setBoolean(5, item.isAvailable());

            int rows = stmt.executeUpdate();
            if (rows == 0) {
                return -1;
            }
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            return -1;
        }
    }

    public boolean deleteMenuItem(int itemId) throws SQLException {
        String sql = "DELETE FROM menu_items WHERE item_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, itemId);
            return stmt.executeUpdate() > 0;
        }
    }
}
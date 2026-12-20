package dao;

import model.Order;
import model.OrderItem;
import model.Invoice;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    private final InventoryDAO inventoryDAO = new InventoryDAO();

    public int checkoutOrder(Order order, List<OrderItem> items, String paymentMode, BigDecimal fallbackStockPerUnit) throws SQLException {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item.");
        }

        String insertOrderSql = "INSERT INTO orders (customer_id, total_amount, order_status) VALUES (?, ?, ?)";
        String insertOrderItemSql = "INSERT INTO order_items (order_id, item_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)";
        String lookupRecipeSql = "SELECT inventory_id, quantity_required FROM menu_item_ingredients WHERE item_id = ?";
        String lookupLegacyIngredientSql = "SELECT ingredient_id FROM menu_items WHERE item_id = ?";
        String insertInvoiceSql = "INSERT INTO invoices (order_id, payment_mode, amount_paid) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int orderId;
            try (PreparedStatement orderStmt = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                if (order.getUserId() != null) {
                    orderStmt.setInt(1, order.getUserId());
                } else {
                    orderStmt.setNull(1, Types.INTEGER);
                }
                orderStmt.setBigDecimal(2, order.getTotalAmount());
                orderStmt.setString(3, order.getStatus() != null ? order.getStatus() : "Completed");
                orderStmt.executeUpdate();

                try (ResultSet keys = orderStmt.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Failed to retrieve generated order_id.");
                    }
                    orderId = keys.getInt(1);
                }
            }

            try (PreparedStatement itemStmt = conn.prepareStatement(insertOrderItemSql);
                 PreparedStatement recipeStmt = conn.prepareStatement(lookupRecipeSql);
                 PreparedStatement legacyStmt = conn.prepareStatement(lookupLegacyIngredientSql)) {

                BigDecimal soldQtyMultiplier;
                for (OrderItem item : items) {
                    BigDecimal subtotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

                    itemStmt.setInt(1, orderId);
                    itemStmt.setInt(2, item.getItemId());
                    itemStmt.setInt(3, item.getQuantity());
                    itemStmt.setBigDecimal(4, item.getUnitPrice());
                    itemStmt.setBigDecimal(5, subtotal);
                    itemStmt.addBatch();

                    soldQtyMultiplier = BigDecimal.valueOf(item.getQuantity());
                    boolean foundRecipeRows = false;

                    recipeStmt.setInt(1, item.getItemId());
                    try (ResultSet rs = recipeStmt.executeQuery()) {
                        while (rs.next()) {
                            foundRecipeRows = true;
                            int inventoryId = rs.getInt("inventory_id");
                            BigDecimal qtyRequiredPerUnit = rs.getBigDecimal("quantity_required");
                            BigDecimal totalDeduct = qtyRequiredPerUnit.multiply(soldQtyMultiplier);

                            boolean deducted = inventoryDAO.deductStock(conn, inventoryId, totalDeduct);
                            if (!deducted) {
                                throw new SQLException("Insufficient inventory stock (ID: " + inventoryId
                                        + ") for menu item ID: " + item.getItemId());
                            }
                        }
                    }

                    if (!foundRecipeRows && fallbackStockPerUnit != null && fallbackStockPerUnit.compareTo(BigDecimal.ZERO) > 0) {
                        legacyStmt.setInt(1, item.getItemId());
                        try (ResultSet rs = legacyStmt.executeQuery()) {
                            if (rs.next()) {
                                int rawIngId = rs.getInt("ingredient_id");
                                if (!rs.wasNull()) {
                                    BigDecimal totalDeduct = fallbackStockPerUnit.multiply(soldQtyMultiplier);
                                    boolean deducted = inventoryDAO.deductStock(conn, rawIngId, totalDeduct);
                                    if (!deducted) {
                                        throw new SQLException("Insufficient inventory stock for menu item ID: " + item.getItemId());
                                    }
                                }
                            }
                        }
                    }
                }
                itemStmt.executeBatch();
            }

            int invoiceId;
            try (PreparedStatement invStmt = conn.prepareStatement(insertInvoiceSql, Statement.RETURN_GENERATED_KEYS)) {
                invStmt.setInt(1, orderId);
                invStmt.setString(2, paymentMode);
                invStmt.setBigDecimal(3, order.getTotalAmount());
                invStmt.executeUpdate();

                try (ResultSet keys = invStmt.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Failed to retrieve generated invoice_id.");
                    }
                    invoiceId = keys.getInt(1);
                }
            }

            conn.commit();
            return invoiceId;

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            if (e instanceof SQLException) {
                throw (SQLException) e;
            }
            throw new SQLException("Checkout transaction failed: " + e.getMessage(), e);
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

    public List<Invoice> getAllInvoices() throws SQLException {
        String sql = """
        SELECT i.invoice_id, i.order_id, i.payment_mode, i.amount_paid,
               COALESCE(i.issued_at, o.order_date) AS bill_time,
               o.order_status
        FROM invoices i
        JOIN orders o ON i.order_id = o.order_id
        ORDER BY i.invoice_id DESC
        """;

        List<Invoice> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Invoice inv = new Invoice();
                inv.setInvoiceId(rs.getInt("invoice_id"));
                inv.setOrderId(rs.getInt("order_id"));
                inv.setPaymentMode(rs.getString("payment_mode"));
                inv.setAmountPaid(rs.getBigDecimal("amount_paid"));
                Timestamp ts = rs.getTimestamp("bill_time");
                inv.setIssuedAt(ts != null ? ts.toLocalDateTime() : null);
                inv.setOrderStatus(rs.getString("order_status"));
                list.add(inv);
            }
        }
        return list;
    }

    public List<OrderItem> getOrderItemsByOrderId(int orderId) throws SQLException {
        String sql = """
            SELECT oi.order_item_id, oi.order_id, oi.item_id, m.item_name,
                   oi.quantity, oi.unit_price, oi.subtotal
            FROM order_items oi
            JOIN menu_items m ON oi.item_id = m.item_id
            WHERE oi.order_id = ?
            ORDER BY oi.order_item_id
            """;

        List<OrderItem> items = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem(
                            rs.getInt("order_item_id"),
                            rs.getInt("order_id"),
                            rs.getInt("item_id"),
                            rs.getInt("quantity"),
                            rs.getBigDecimal("unit_price"),
                            rs.getBigDecimal("subtotal")
                    );
                    item.setItemName(rs.getString("item_name"));
                    items.add(item);
                }
            }
        }
        return items;
    }
}
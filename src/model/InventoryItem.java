package model;

import java.math.BigDecimal;

public class InventoryItem {
    private int inventoryId;
    private String ingredientName;
    private BigDecimal stockQuantity;
    private String unitOfMeasure;
    private BigDecimal reorderLevel;

    public InventoryItem() {
    }

    public InventoryItem(int inventoryId, String ingredientName, BigDecimal stockQuantity,
                         String unitOfMeasure, BigDecimal reorderLevel) {
        this.inventoryId = inventoryId;
        this.ingredientName = ingredientName;
        this.stockQuantity = stockQuantity;
        this.unitOfMeasure = unitOfMeasure;
        this.reorderLevel = reorderLevel;
    }

    public int getInventoryId() {
        return inventoryId;
    }

    public void setInventoryId(int inventoryId) {
        this.inventoryId = inventoryId;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public void setIngredientName(String ingredientName) {
        this.ingredientName = ingredientName;
    }

    public BigDecimal getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(BigDecimal stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getUnitOfMeasure() {
        return unitOfMeasure;
    }

    public void setUnitOfMeasure(String unitOfMeasure) {
        this.unitOfMeasure = unitOfMeasure;
    }

    public BigDecimal getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(BigDecimal reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public boolean isLowStock() {
        if (stockQuantity == null || reorderLevel == null) {
            return false;
        }
        return stockQuantity.compareTo(reorderLevel) <= 0;
    }

    @Override
    public String toString() {
        return "InventoryItem{" +
                "inventoryId=" + inventoryId +
                ", ingredientName='" + ingredientName + '\'' +
                ", stockQuantity=" + stockQuantity +
                ", unitOfMeasure='" + unitOfMeasure + '\'' +
                '}';
    }
}
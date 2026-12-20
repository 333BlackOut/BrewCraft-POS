package model;

import java.math.BigDecimal;

public class RecipeIngredient {
    private int inventoryId;
    private String ingredientName;
    private String unitOfMeasure;
    private BigDecimal quantityRequired;

    public RecipeIngredient() {
    }

    public RecipeIngredient(int inventoryId, String ingredientName, String unitOfMeasure, BigDecimal quantityRequired) {
        this.inventoryId = inventoryId;
        this.ingredientName = ingredientName;
        this.unitOfMeasure = unitOfMeasure;
        this.quantityRequired = quantityRequired;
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

    public String getUnitOfMeasure() {
        return unitOfMeasure;
    }

    public void setUnitOfMeasure(String unitOfMeasure) {
        this.unitOfMeasure = unitOfMeasure;
    }

    public BigDecimal getQuantityRequired() {
        return quantityRequired;
    }

    public void setQuantityRequired(BigDecimal quantityRequired) {
        this.quantityRequired = quantityRequired;
    }
}
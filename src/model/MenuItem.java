package model;

import java.math.BigDecimal;

public class MenuItem {
    private int itemId;
    private int categoryId;
    private Integer ingredientId;
    private String itemName;
    private BigDecimal price;
    private boolean available;

    public MenuItem() {
    }

    public MenuItem(int itemId, int categoryId, Integer ingredientId, String itemName, BigDecimal price, boolean available) {
        this.itemId = itemId;
        this.categoryId = categoryId;
        this.ingredientId = ingredientId;
        this.itemName = itemName;
        this.price = price;
        this.available = available;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(Integer ingredientId) {
        this.ingredientId = ingredientId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return "MenuItem{" +
                "itemId=" + itemId +
                ", itemName='" + itemName + '\'' +
                ", price=" + price +
                ", available=" + available +
                '}';
    }
}
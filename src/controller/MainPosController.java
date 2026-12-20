package controller;

import dao.InventoryDAO;
import dao.MenuDAO;
import dao.OrderDAO;
import dao.UserDAO;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import model.InventoryItem;
import model.Invoice;
import model.MenuItem;
import model.Order;
import model.OrderItem;
import model.RecipeIngredient;
import model.User;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class MainPosController {

    private static final DecimalFormat PRICE_FORMAT = new DecimalFormat("#,##0.00");

    public static class CartLine {
        private final MenuItem menuItem;
        private int quantity;

        public CartLine(MenuItem menuItem, int quantity) {
            this.menuItem = menuItem;
            this.quantity = quantity;
        }

        public MenuItem getMenuItem() {
            return menuItem;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public BigDecimal getSubtotal() {
            return menuItem.getPrice().multiply(BigDecimal.valueOf(quantity));
        }
    }

    @FXML private Label userBannerLabel;
    @FXML private Label roleBadgeLabel;
    @FXML private TabPane workspaceTabs;
    @FXML private Tab adminInventoryTab;

    // Menu table
    @FXML private TextField menuSearchField;
    @FXML private ComboBox<String> categoryFilterCombo;
    @FXML private TableView<MenuItem> posMenuTable;
    @FXML private TableColumn<MenuItem, Integer> menuIdCol;
    @FXML private TableColumn<MenuItem, String> menuCategoryCol;
    @FXML private TableColumn<MenuItem, String> menuNameCol;
    @FXML private TableColumn<MenuItem, BigDecimal> menuPriceCol;
    @FXML private TableColumn<MenuItem, String> menuAvailCol;
    @FXML private Spinner<Integer> quantitySpinner;

    // Cart table
    @FXML private TableView<CartLine> cartTable;
    @FXML private TableColumn<CartLine, String> cartItemCol;
    @FXML private TableColumn<CartLine, Integer> cartQtyCol;
    @FXML private TableColumn<CartLine, BigDecimal> cartSubtotalCol;
    @FXML private ComboBox<String> paymentModeCombo;
    @FXML private Label totalLabel;
    @FXML private Label posStatusLabel;

    // Admin Inventory
    @FXML private TableView<InventoryItem> inventoryTable;
    @FXML private TableColumn<InventoryItem, Integer> invIdCol;
    @FXML private TableColumn<InventoryItem, String> invNameCol;
    @FXML private TableColumn<InventoryItem, BigDecimal> invQtyCol;
    @FXML private TableColumn<InventoryItem, String> invUnitCol;
    @FXML private TextField restockAmountField;
    @FXML private Label adminStatusLabel;
    @FXML private Label ingredientFormModeLabel;
    @FXML private TextField invNameField;
    @FXML private TextField invStockField;
    @FXML private TextField invUnitField;
    @FXML private TextField invReorderField;
    @FXML private Button addInventoryBtn;
    @FXML private Button saveInventoryEditBtn;

    // Admin Menu & Recipes
    @FXML private Tab adminMenuTab;
    @FXML private TableView<MenuItem> adminMenuTable;
    @FXML private TableColumn<MenuItem, Integer> adminMenuIdCol;
    @FXML private TableColumn<MenuItem, String> adminMenuNameCol;
    @FXML private TableColumn<MenuItem, BigDecimal> adminMenuPriceCol;
    @FXML private TableColumn<MenuItem, Integer> adminMenuCatCol;
    @FXML private TableColumn<MenuItem, Integer> adminMenuIngCol;
    @FXML private TableColumn<MenuItem, String> adminMenuAvailCol;
    @FXML private Label menuFormModeLabel;
    @FXML private TextField menuItemNameField;
    @FXML private TextField menuItemPriceField;
    @FXML private TextField menuCategoryIdField;
    @FXML private ComboBox<InventoryItem> menuIngredientCombo;
    @FXML private CheckBox menuAvailableCheckBox;
    @FXML private Label menuAdminStatusLabel;
    @FXML private TextField recipeQtyField;
    @FXML private TableView<RecipeIngredient> recipeTable;
    @FXML private TableColumn<RecipeIngredient, String> recipeIngNameCol;
    @FXML private TableColumn<RecipeIngredient, BigDecimal> recipeQtyCol;
    @FXML private TableColumn<RecipeIngredient, String> recipeUnitCol;
    @FXML private Button addMenuItemBtn;
    @FXML private Button saveMenuEditBtn;

    // Admin Users
    @FXML private Tab adminUsersTab;
    @FXML private TextField newFullNameField;
    @FXML private TextField newUsernameField;
    @FXML private PasswordField newPasswordField;
    @FXML private ComboBox<String> newUserRoleCombo;
    @FXML private Label userMgmtStatusLabel;
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> userIdCol;
    @FXML private TableColumn<User, String> userFullNameCol;
    @FXML private TableColumn<User, String> userUsernameCol;
    @FXML private TableColumn<User, String> userRoleCol;
    @FXML private Label userFormModeLabel;
    @FXML private Button createUserBtn;
    @FXML private Button saveUserEditBtn;

    // Invoices
    @FXML private TextField invoiceSearchField;
    @FXML private TableView<Invoice> invoicesTable;
    @FXML private TableColumn<Invoice, Integer> invInvoiceIdCol;
    @FXML private TableColumn<Invoice, Integer> invOrderIdCol;
    @FXML private TableColumn<Invoice, String> invPaymentCol;
    @FXML private TableColumn<Invoice, BigDecimal> invAmountCol;
    @FXML private TableColumn<Invoice, String> invStatusCol;
    @FXML private TableColumn<Invoice, String> invDateCol;
    @FXML private Label invoiceDetailsLabel;
    @FXML private TableView<OrderItem> invoiceItemsTable;
    @FXML private TableColumn<OrderItem, String> invItemNameCol;
    @FXML private TableColumn<OrderItem, Integer> invItemQtyCol;
    @FXML private TableColumn<OrderItem, BigDecimal> invItemPriceCol;
    @FXML private TableColumn<OrderItem, BigDecimal> invItemSubCol;
    @FXML private Label invoicesStatusLabel;

    private final UserDAO userDAO = new UserDAO();
    private final MenuDAO menuDAO = new MenuDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    private final ObservableList<MenuItem> menuMaster = FXCollections.observableArrayList();
    private final ObservableList<CartLine> cartLines = FXCollections.observableArrayList();
    private final ObservableList<InventoryItem> inventoryMaster = FXCollections.observableArrayList();
    private final ObservableList<User> usersMaster = FXCollections.observableArrayList();
    private final ObservableList<Invoice> invoicesMaster = FXCollections.observableArrayList();
    private final ObservableList<OrderItem> selectedInvoiceItems = FXCollections.observableArrayList();
    private final ObservableList<RecipeIngredient> currentRecipeList = FXCollections.observableArrayList();

    private FilteredList<MenuItem> filteredMenu;
    private Integer editingUserId = null;
    private Integer editingMenuItemId = null;
    private Integer editingInventoryId = null;
    private User currentUser;

    @FXML
    public void initialize() {
        setupMenuTable();
        setupCartTable();
        setupInventoryTable();
        setupAdminMenuTable();
        setupUsersTable();
        setupInvoicesTable();
        syncFormModeButtons();

        quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 25, 1));
        paymentModeCombo.setItems(FXCollections.observableArrayList("CASH", "UPI", "CARD"));
        paymentModeCombo.getSelectionModel().selectFirst();
        newUserRoleCombo.setItems(FXCollections.observableArrayList("CASHIER", "ADMIN"));
        newUserRoleCombo.getSelectionModel().selectFirst();

        loadAllData();
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        String role = (user.getRole() != null) ? user.getRole().trim().toUpperCase() : "CASHIER";
        userBannerLabel.setText("Operator: " + user.getFullName() + " (@" + user.getUsername() + ")");
        roleBadgeLabel.setText(role);

        boolean isAdmin = "ADMIN".equals(role);
        adminInventoryTab.setDisable(!isAdmin);
        if (!isAdmin) {
            adminInventoryTab.setText("Inventory (Admin Only)");
        }

        adminUsersTab.setDisable(!isAdmin);
        if (!isAdmin) {
            adminUsersTab.setText("Staff & Users (Admin Only)");
        }

        adminMenuTab.setDisable(!isAdmin);
        if (!isAdmin) {
            adminMenuTab.setText("Menu Manager (Admin Only)");
        }
    }

    private void setupMenuTable() {
        menuIdCol.setCellValueFactory(new PropertyValueFactory<>("itemId"));
        menuCategoryCol.setCellValueFactory(c ->
                new SimpleStringProperty(formatCategoryLabel(c.getValue().getCategoryId())));
        menuNameCol.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        menuPriceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        menuPriceCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal price, boolean empty) {
                super.updateItem(price, empty);
                setText((empty || price == null) ? null : "₹ " + PRICE_FORMAT.format(price));
            }
        });
        menuAvailCol.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().isAvailable() ? "Available" : "Sold Out"));

        filteredMenu = new FilteredList<>(menuMaster, p -> true);
        menuSearchField.textProperty().addListener((obs, oldVal, newVal) -> applyMenuFilters());
        if (categoryFilterCombo != null) {
            categoryFilterCombo.valueProperty().addListener((obs, oldVal, newVal) -> applyMenuFilters());
        }
        posMenuTable.setItems(filteredMenu);
    }

    private void setupCartTable() {
        cartItemCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMenuItem().getItemName()));
        cartQtyCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getQuantity()).asObject());
        cartSubtotalCol.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getSubtotal()));
        cartSubtotalCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal sub, boolean empty) {
                super.updateItem(sub, empty);
                setText((empty || sub == null) ? null : "₹ " + PRICE_FORMAT.format(sub));
            }
        });
        cartTable.setItems(cartLines);
    }

    private void setupInventoryTable() {
        invIdCol.setCellValueFactory(new PropertyValueFactory<>("inventoryId"));
        invNameCol.setCellValueFactory(new PropertyValueFactory<>("ingredientName"));
        invQtyCol.setCellValueFactory(new PropertyValueFactory<>("stockQuantity"));
        invUnitCol.setCellValueFactory(new PropertyValueFactory<>("unitOfMeasure"));
        inventoryTable.setItems(inventoryMaster);
    }

    private void setupAdminMenuTable() {
        adminMenuIdCol.setCellValueFactory(new PropertyValueFactory<>("itemId"));
        adminMenuNameCol.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        adminMenuPriceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        adminMenuCatCol.setCellValueFactory(new PropertyValueFactory<>("categoryId"));
        adminMenuIngCol.setCellValueFactory(new PropertyValueFactory<>("ingredientId"));
        adminMenuAvailCol.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().isAvailable() ? "Yes" : "No"));
        adminMenuTable.setItems(menuMaster);

        menuIngredientCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(InventoryItem item) {
                if (item == null) return "No Linked Ingredient";
                return item.getIngredientName() + " (" + item.getUnitOfMeasure() + ")";
            }

            @Override
            public InventoryItem fromString(String string) {
                return null;
            }
        });

        recipeIngNameCol.setCellValueFactory(new PropertyValueFactory<>("ingredientName"));
        recipeQtyCol.setCellValueFactory(new PropertyValueFactory<>("quantityRequired"));
        recipeUnitCol.setCellValueFactory(new PropertyValueFactory<>("unitOfMeasure"));
        recipeTable.setItems(currentRecipeList);
    }

    private void setupUsersTable() {
        userIdCol.setCellValueFactory(new PropertyValueFactory<>("userId"));
        userFullNameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        userUsernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        userRoleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        usersTable.setItems(usersMaster);
    }

    private void setupInvoicesTable() {
        invInvoiceIdCol.setCellValueFactory(new PropertyValueFactory<>("invoiceId"));
        invOrderIdCol.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        invPaymentCol.setCellValueFactory(new PropertyValueFactory<>("paymentMode"));
        invAmountCol.setCellValueFactory(new PropertyValueFactory<>("amountPaid"));
        invAmountCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal amt, boolean empty) {
                super.updateItem(amt, empty);
                setText((empty || amt == null) ? null : "₹ " + PRICE_FORMAT.format(amt));
            }
        });
        invStatusCol.setCellValueFactory(new PropertyValueFactory<>("orderStatus"));
        invDateCol.setCellValueFactory(new PropertyValueFactory<>("issuedAtFormatted"));

        FilteredList<Invoice> filteredInvoices = new FilteredList<>(invoicesMaster, p -> true);
        invoiceSearchField.textProperty().addListener((obs, oldVal, newVal) -> {
            String q = (newVal == null) ? "" : newVal.trim().toLowerCase();
            filteredInvoices.setPredicate(inv -> {
                if (q.isEmpty()) return true;
                return String.valueOf(inv.getInvoiceId()).contains(q)
                        || String.valueOf(inv.getOrderId()).contains(q)
                        || (inv.getPaymentMode() != null && inv.getPaymentMode().toLowerCase().contains(q));
            });
        });
        invoicesTable.setItems(filteredInvoices);

        invItemNameCol.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        invItemQtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        invItemPriceCol.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        invItemSubCol.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        invoiceItemsTable.setItems(selectedInvoiceItems);
    }

    private void syncFormModeButtons() {
        boolean editingMenu = (editingMenuItemId != null);
        if (addMenuItemBtn != null) {
            addMenuItemBtn.setDisable(editingMenu);
        }
        if (saveMenuEditBtn != null) {
            saveMenuEditBtn.setDisable(!editingMenu);
        }

        boolean editingInv = (editingInventoryId != null);
        if (addInventoryBtn != null) {
            addInventoryBtn.setDisable(editingInv);
        }
        if (saveInventoryEditBtn != null) {
            saveInventoryEditBtn.setDisable(!editingInv);
        }

        boolean editingUser = (editingUserId != null);
        if (createUserBtn != null) {
            createUserBtn.setDisable(editingUser);
        }
        if (saveUserEditBtn != null) {
            saveUserEditBtn.setDisable(!editingUser);
        }
    }

    private void applyMenuFilters() {
        if (filteredMenu == null) return;

        String query = (menuSearchField.getText() == null)
                ? ""
                : menuSearchField.getText().trim().toLowerCase();
        String selectedCategory = (categoryFilterCombo != null)
                ? categoryFilterCombo.getValue()
                : "All Categories";

        filteredMenu.setPredicate(item -> {
            if (item == null) return false;

            boolean matchesSearch = query.isEmpty()
                    || (item.getItemName() != null && item.getItemName().toLowerCase().contains(query));

            String itemCategoryLabel = formatCategoryLabel(item.getCategoryId());
            boolean matchesCategory = selectedCategory == null
                    || "All Categories".equals(selectedCategory)
                    || itemCategoryLabel.equals(selectedCategory);

            return matchesSearch && matchesCategory;
        });
    }

    private String formatCategoryLabel(int categoryId) {
        return switch (categoryId) {
            case 1 -> "Coffee & Beverages";
            case 2 -> "Snacks & Bakery";
            default -> "Category #" + categoryId;
        };
    }

    private void refreshCategoryFilterOptions() {
        if (categoryFilterCombo == null) return;

        String previous = categoryFilterCombo.getValue();
        ObservableList<String> options = FXCollections.observableArrayList("All Categories");
        for (MenuItem m : menuMaster) {
            String label = formatCategoryLabel(m.getCategoryId());
            if (!options.contains(label)) {
                options.add(label);
            }
        }
        categoryFilterCombo.setItems(options);

        if (previous != null && options.contains(previous)) {
            categoryFilterCombo.setValue(previous);
        } else {
            categoryFilterCombo.getSelectionModel().selectFirst();
        }
    }

    private void loadAllData() {
        try {
            menuMaster.setAll(menuDAO.getAllMenuItems());
            inventoryMaster.setAll(inventoryDAO.getAllInventoryItems());
            InventoryItem previousSelection = menuIngredientCombo.getValue();
            ObservableList<InventoryItem> comboItems = FXCollections.observableArrayList();
            comboItems.add(null);
            comboItems.addAll(inventoryMaster);
            usersMaster.setAll(userDAO.getAllUsers());
            menuIngredientCombo.setItems(comboItems);
            invoicesMaster.setAll(orderDAO.getAllInvoices());
            refreshCategoryFilterOptions();
            applyMenuFilters();
            if (previousSelection != null) {
                for (InventoryItem inv : inventoryMaster) {
                    if (inv.getInventoryId() == previousSelection.getInventoryId()) {
                        menuIngredientCombo.setValue(inv);
                        break;
                    }
                }
            }
        } catch (SQLException e) {
            posStatusLabel.setText("Database load error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRefreshData() {
        loadAllData();
        posStatusLabel.setText("Menu & stock refreshed.");
    }

    @FXML
    private void handleAddToCart() {
        MenuItem selected = posMenuTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            posStatusLabel.setText("Select a menu item first.");
            return;
        }
        if (!selected.isAvailable()) {
            posStatusLabel.setText("'" + selected.getItemName() + "' is marked Sold Out.");
            return;
        }

        int qty = quantitySpinner.getValue();
        for (CartLine line : cartLines) {
            if (line.getMenuItem().getItemId() == selected.getItemId()) {
                line.setQuantity(line.getQuantity() + qty);
                cartTable.refresh();
                updateTotal();
                posStatusLabel.setText("Updated " + selected.getItemName() + " quantity.");
                return;
            }
        }

        cartLines.add(new CartLine(selected, qty));
        updateTotal();
        posStatusLabel.setText("Added " + qty + " x " + selected.getItemName());
    }

    @FXML
    private void handleRemoveCartItem() {
        CartLine selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            cartLines.remove(selected);
            updateTotal();
        }
    }

    @FXML
    private void handleClearCart() {
        cartLines.clear();
        updateTotal();
        posStatusLabel.setText("Cart cleared.");
    }

    private BigDecimal calculateTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (CartLine line : cartLines) {
            total = total.add(line.getSubtotal());
        }
        return total;
    }

    private void updateTotal() {
        totalLabel.setText("₹ " + PRICE_FORMAT.format(calculateTotal()));
    }

    @FXML
    private void handleCheckout() {
        if (cartLines.isEmpty()) {
            posStatusLabel.setText("Add at least one item before checkout.");
            return;
        }

        BigDecimal totalAmount = calculateTotal();
        String paymentMode = paymentModeCombo.getValue();

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartLine line : cartLines) {
            MenuItem m = line.getMenuItem();
            orderItems.add(new OrderItem(
                    0,
                    0,
                    m.getItemId(),
                    line.getQuantity(),
                    m.getPrice(),
                    line.getSubtotal()
            ));
        }

        Order order = new Order(0, null, "Walk-in Customer", totalAmount, "Completed", null);

        try {
            int invoiceId = orderDAO.checkoutOrder(order, orderItems, paymentMode, BigDecimal.ZERO);
            cartLines.clear();
            updateTotal();
            loadAllData();
            posStatusLabel.setText("Order completed! Invoice #" + invoiceId);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Invoice Generated");
            alert.setHeaderText("Checkout Successful");
            alert.setContentText("Invoice ID: #" + invoiceId + "\nPayment Mode: " + paymentMode
                    + "\nTotal Paid: ₹ " + PRICE_FORMAT.format(totalAmount));
            alert.showAndWait();
        } catch (SQLException e) {
            posStatusLabel.setText("Checkout failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRestockSelected() {
        InventoryItem selected = inventoryTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            adminStatusLabel.setText("Select an ingredient row first.");
            return;
        }

        try {
            BigDecimal addQty = new BigDecimal(restockAmountField.getText().trim());
            if (addQty.compareTo(BigDecimal.ZERO) <= 0) {
                adminStatusLabel.setText("Enter a positive restock quantity.");
                return;
            }

            boolean updated = inventoryDAO.addStock(selected.getInventoryId(), addQty);
            if (updated) {
                restockAmountField.clear();
                loadAllData();
                adminStatusLabel.setText("Added " + addQty + " " + selected.getUnitOfMeasure()
                        + " to " + selected.getIngredientName() + ".");
            } else {
                adminStatusLabel.setText("No inventory row updated.");
            }
        } catch (NumberFormatException e) {
            adminStatusLabel.setText("Invalid number format for restock quantity.");
        } catch (SQLException e) {
            adminStatusLabel.setText("Restock failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() {
        try {
            URL fxmlUrl = getClass().getResource("/view/MenuBrowseView.fxml");
            if (fxmlUrl == null) return;
            Parent root = FXMLLoader.load(fxmlUrl);
            Stage currentStage = (Stage) workspaceTabs.getScene().getWindow();
            currentStage.close();

            Stage menuStage = new Stage();
            menuStage.setTitle("BrewCraft POS - Customer Menu");
            menuStage.setScene(new Scene(root));
            menuStage.setMaximized(true);
            menuStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCreateUser() {
        String fullName = newFullNameField.getText();
        String username = newUsernameField.getText();
        String password = newPasswordField.getText();
        String role = newUserRoleCombo.getValue();

        if (fullName == null || fullName.isBlank()
                || username == null || username.isBlank()
                || password == null || password.isEmpty()) {
            userMgmtStatusLabel.setText("Please fill in full name, username, and password.");
            return;
        }

        try {
            boolean created = userDAO.createUser(username.trim(), password, role, fullName.trim());
            if (created) {
                newFullNameField.clear();
                newUsernameField.clear();
                newPasswordField.clear();
                userMgmtStatusLabel.setText("Created " + role + " account for '" + username.trim() + "'.");
            } else {
                userMgmtStatusLabel.setText("User could not be created.");
            }
            loadAllData();
        } catch (SQLException e) {
            userMgmtStatusLabel.setText("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLoadSelectedIngredient() {
        InventoryItem selected = inventoryTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            adminStatusLabel.setText("Select an ingredient row first to edit.");
            return;
        }

        editingInventoryId = selected.getInventoryId();
        syncFormModeButtons();
        invNameField.setText(selected.getIngredientName());
        invStockField.setText(selected.getStockQuantity() != null ? selected.getStockQuantity().toPlainString() : "0");
        invUnitField.setText(selected.getUnitOfMeasure());
        invReorderField.setText(selected.getReorderLevel() != null ? selected.getReorderLevel().toPlainString() : "0");
        ingredientFormModeLabel.setText("EDITING INGREDIENT #" + editingInventoryId + " (" + selected.getIngredientName() + ")");
        adminStatusLabel.setText("Loaded ingredient #" + editingInventoryId + " for editing.");
    }

    @FXML
    private void handleClearIngredientForm() {
        editingInventoryId = null;
        syncFormModeButtons();
        invNameField.clear();
        invStockField.clear();
        invUnitField.clear();
        invReorderField.clear();
        ingredientFormModeLabel.setText("ADD NEW INGREDIENT");
    }

    @FXML
    private void handleAddIngredient() {
        String name = invNameField.getText();
        String unit = invUnitField.getText();

        if (name == null || name.isBlank() || unit == null || unit.isBlank()) {
            adminStatusLabel.setText("Enter both ingredient name and unit of measure.");
            return;
        }

        try {
            BigDecimal stockQty = new BigDecimal(invStockField.getText().trim());
            BigDecimal reorderLevel = new BigDecimal(invReorderField.getText().trim());

            if (stockQty.compareTo(BigDecimal.ZERO) < 0 || reorderLevel.compareTo(BigDecimal.ZERO) < 0) {
                adminStatusLabel.setText("Stock quantity and reorder level cannot be negative.");
                return;
            }

            boolean added = inventoryDAO.addInventoryItem(name, stockQty, unit, reorderLevel);
            if (added) {
                handleClearIngredientForm();
                loadAllData();
                adminStatusLabel.setText("Added ingredient '" + name.trim() + "'.");
            } else {
                adminStatusLabel.setText("Could not add ingredient.");
            }
        } catch (NumberFormatException e) {
            adminStatusLabel.setText("Enter valid numbers for stock quantity and reorder level.");
        } catch (SQLException e) {
            adminStatusLabel.setText("Database error adding ingredient: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSaveIngredientEdit() {
        if (editingInventoryId == null) {
            adminStatusLabel.setText("Click 'Load Selected to Edit' first to choose an ingredient.");
            return;
        }

        String name = invNameField.getText();
        String unit = invUnitField.getText();

        if (name == null || name.isBlank() || unit == null || unit.isBlank()) {
            adminStatusLabel.setText("Enter both ingredient name and unit of measure.");
            return;
        }

        try {
            BigDecimal stockQty = new BigDecimal(invStockField.getText().trim());
            BigDecimal reorderLevel = new BigDecimal(invReorderField.getText().trim());

            if (stockQty.compareTo(BigDecimal.ZERO) < 0 || reorderLevel.compareTo(BigDecimal.ZERO) < 0) {
                adminStatusLabel.setText("Stock quantity and reorder level cannot be negative.");
                return;
            }

            boolean updated = inventoryDAO.updateInventoryItem(
                    editingInventoryId, name, stockQty, unit, reorderLevel);
            if (updated) {
                int updatedId = editingInventoryId;
                handleClearIngredientForm();
                loadAllData();
                adminStatusLabel.setText("Updated ingredient #" + updatedId + ".");
            } else {
                adminStatusLabel.setText("No ingredient row was updated.");
            }
        } catch (NumberFormatException e) {
            adminStatusLabel.setText("Enter valid numbers for stock quantity and reorder level.");
        } catch (SQLException e) {
            adminStatusLabel.setText("Database error updating ingredient: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleClearMenuForm() {
        currentRecipeList.clear();
        recipeQtyField.clear();
        editingMenuItemId = null;
        syncFormModeButtons();
        menuItemNameField.clear();
        menuItemPriceField.clear();
        menuCategoryIdField.clear();
        menuIngredientCombo.getSelectionModel().selectFirst();
        menuAvailableCheckBox.setSelected(true);
        menuFormModeLabel.setText("ADD NEW MENU ITEM");
    }

    @FXML
    private void handleLoadSelectedMenuItem() {
        MenuItem selected = adminMenuTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            menuAdminStatusLabel.setText("Select a menu item row first to edit.");
            return;
        }

        editingMenuItemId = selected.getItemId();
        syncFormModeButtons();
        menuItemNameField.setText(selected.getItemName());
        menuItemPriceField.setText(selected.getPrice() != null ? selected.getPrice().toPlainString() : "");
        menuCategoryIdField.setText(String.valueOf(selected.getCategoryId()));
        menuAvailableCheckBox.setSelected(selected.isAvailable());

        menuIngredientCombo.getSelectionModel().selectFirst();
        if (selected.getIngredientId() != null) {
            for (InventoryItem inv : inventoryMaster) {
                if (inv.getInventoryId() == selected.getIngredientId()) {
                    menuIngredientCombo.setValue(inv);
                    break;
                }
            }
        }

        try {
            currentRecipeList.setAll(menuDAO.getRecipeForMenuItem(selected.getItemId()));
            menuFormModeLabel.setText("EDITING MENU ITEM #" + editingMenuItemId + " (" + selected.getItemName() + ")");
            menuAdminStatusLabel.setText("Loaded menu item #" + editingMenuItemId + " for editing.");
        } catch (SQLException e) {
            menuAdminStatusLabel.setText("Error loading recipe: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAddMenuItem() {
        String name = menuItemNameField.getText();
        if (name == null || name.isBlank()) {
            menuAdminStatusLabel.setText("Enter a menu item name.");
            return;
        }

        try {
            BigDecimal price = new BigDecimal(menuItemPriceField.getText().trim());
            int categoryId = Integer.parseInt(menuCategoryIdField.getText().trim());
            if (price.compareTo(BigDecimal.ZERO) <= 0 || categoryId <= 0) {
                menuAdminStatusLabel.setText("Price must be greater than 0 and category ID must be positive.");
                return;
            }

            InventoryItem chosenIng = menuIngredientCombo.getValue();
            Integer ingredientId = (chosenIng != null) ? chosenIng.getInventoryId() : null;

            MenuItem newItem = new MenuItem(
                    0,
                    categoryId,
                    ingredientId,
                    name.trim(),
                    price,
                    menuAvailableCheckBox.isSelected()
            );

            int createdItemId = menuDAO.addMenuItemAndReturnId(newItem);
            if (createdItemId > 0) {
                menuDAO.saveRecipeForMenuItem(createdItemId, new ArrayList<>(currentRecipeList));
                handleClearMenuForm();
                loadAllData();
                menuAdminStatusLabel.setText("Added menu item '" + name.trim() + "' with recipe.");
            } else {
                menuAdminStatusLabel.setText("Could not add menu item.");
            }
        } catch (NumberFormatException e) {
            menuAdminStatusLabel.setText("Enter a valid numeric price and category ID.");
        } catch (SQLException e) {
            menuAdminStatusLabel.setText("Database error adding menu item: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSaveMenuItemEdit() {
        if (editingMenuItemId == null) {
            menuAdminStatusLabel.setText("Click 'Load Selected to Edit' first to choose a menu item.");
            return;
        }

        String name = menuItemNameField.getText();
        if (name == null || name.isBlank()) {
            menuAdminStatusLabel.setText("Enter a menu item name.");
            return;
        }

        try {
            BigDecimal price = new BigDecimal(menuItemPriceField.getText().trim());
            int categoryId = Integer.parseInt(menuCategoryIdField.getText().trim());
            if (price.compareTo(BigDecimal.ZERO) <= 0 || categoryId <= 0) {
                menuAdminStatusLabel.setText("Price must be greater than 0 and category ID must be positive.");
                return;
            }

            InventoryItem chosenIng = menuIngredientCombo.getValue();
            Integer ingredientId = (chosenIng != null) ? chosenIng.getInventoryId() : null;

            MenuItem updatedItem = new MenuItem(
                    editingMenuItemId,
                    categoryId,
                    ingredientId,
                    name.trim(),
                    price,
                    menuAvailableCheckBox.isSelected()
            );

            if (menuDAO.updateMenuItem(updatedItem)) {
                int updatedId = editingMenuItemId;
                menuDAO.saveRecipeForMenuItem(updatedId, new ArrayList<>(currentRecipeList));
                handleClearMenuForm();
                loadAllData();
                menuAdminStatusLabel.setText("Updated menu item #" + updatedId + " and its recipe.");
            } else {
                menuAdminStatusLabel.setText("No menu item row was updated.");
            }
        } catch (NumberFormatException e) {
            menuAdminStatusLabel.setText("Enter a valid numeric price and category ID.");
        } catch (SQLException e) {
            menuAdminStatusLabel.setText("Database error updating menu item: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAddOrUpdateRecipeIngredient() {
        InventoryItem chosenIng = menuIngredientCombo.getValue();
        if (chosenIng == null) {
            menuAdminStatusLabel.setText("Choose an ingredient from the dropdown first.");
            return;
        }

        BigDecimal qtyRequired;
        try {
            qtyRequired = new BigDecimal(recipeQtyField.getText().trim());
            if (qtyRequired.compareTo(BigDecimal.ZERO) <= 0) {
                menuAdminStatusLabel.setText("Recipe quantity must be greater than 0.");
                return;
            }
        } catch (NumberFormatException e) {
            menuAdminStatusLabel.setText("Enter a valid number for recipe quantity.");
            return;
        }

        for (RecipeIngredient row : currentRecipeList) {
            if (row.getInventoryId() == chosenIng.getInventoryId()) {
                row.setQuantityRequired(qtyRequired);
                recipeTable.refresh();
                recipeQtyField.clear();
                menuAdminStatusLabel.setText("Updated quantity for " + chosenIng.getIngredientName() + ".");
                return;
            }
        }

        currentRecipeList.add(new RecipeIngredient(
                chosenIng.getInventoryId(),
                chosenIng.getIngredientName(),
                chosenIng.getUnitOfMeasure(),
                qtyRequired
        ));
        recipeQtyField.clear();
        menuAdminStatusLabel.setText("Added " + chosenIng.getIngredientName() + " to recipe.");
    }

    @FXML
    private void handleRemoveRecipeIngredient() {
        RecipeIngredient selected = recipeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            menuAdminStatusLabel.setText("Select a recipe ingredient row to remove.");
            return;
        }
        currentRecipeList.remove(selected);
        menuAdminStatusLabel.setText("Removed " + selected.getIngredientName() + " from recipe.");
    }

    @FXML
    private void handleDeleteSelectedIngredient() {
        InventoryItem selected = inventoryTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            adminStatusLabel.setText("Select an ingredient row first to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Ingredient");
        confirm.setHeaderText("Delete '" + selected.getIngredientName() + "'?");
        confirm.setContentText("This cannot be undone. Ingredients still used in a recipe cannot be deleted.");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            if (inventoryDAO.deleteInventoryItem(selected.getInventoryId())) {
                if (editingInventoryId != null && editingInventoryId == selected.getInventoryId()) {
                    handleClearIngredientForm();
                }
                loadAllData();
                adminStatusLabel.setText("Deleted ingredient '" + selected.getIngredientName() + "'.");
            } else {
                adminStatusLabel.setText("No ingredient row was deleted.");
            }
        } catch (SQLException e) {
            adminStatusLabel.setText("Cannot delete ingredient (it may be used in a recipe): " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDeleteSelectedMenuItem() {
        MenuItem selected = adminMenuTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            menuAdminStatusLabel.setText("Select a menu item row first to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Menu Item");
        confirm.setHeaderText("Delete '" + selected.getItemName() + "'?");
        confirm.setContentText("This removes the menu item and its recipe links.");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            if (menuDAO.deleteMenuItem(selected.getItemId())) {
                if (editingMenuItemId != null && editingMenuItemId == selected.getItemId()) {
                    handleClearMenuForm();
                }
                loadAllData();
                menuAdminStatusLabel.setText("Deleted menu item '" + selected.getItemName() + "'.");
            } else {
                menuAdminStatusLabel.setText("No menu item row was deleted.");
            }
        } catch (SQLException e) {
            menuAdminStatusLabel.setText("Database error deleting menu item (item may exist in past orders): " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleClearUserForm() {
        editingUserId = null;
        syncFormModeButtons();
        newFullNameField.clear();
        newUsernameField.clear();
        newPasswordField.clear();
        newUserRoleCombo.getSelectionModel().selectFirst();
        userFormModeLabel.setText("ADD NEW USER");
    }

    @FXML
    private void handleLoadSelectedUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            userMgmtStatusLabel.setText("Select a user row first to edit.");
            return;
        }

        editingUserId = selected.getUserId();
        syncFormModeButtons();
        newFullNameField.setText(selected.getFullName());
        newUsernameField.setText(selected.getUsername());
        newPasswordField.clear();
        if (selected.getRole() != null) {
            newUserRoleCombo.setValue(selected.getRole().trim().toUpperCase());
        }
        userFormModeLabel.setText("EDITING USER #" + editingUserId + " (@" + selected.getUsername() + ")");
        userMgmtStatusLabel.setText("Loaded @" + selected.getUsername() + " (leave password blank to keep current password).");
    }

    @FXML
    private void handleSaveUserEdit() {
        if (editingUserId == null) {
            userMgmtStatusLabel.setText("Click 'Load Selected to Edit' first to choose a user.");
            return;
        }

        String fullName = newFullNameField.getText();
        String username = newUsernameField.getText();
        String password = newPasswordField.getText();
        String role = newUserRoleCombo.getValue();

        if (fullName == null || fullName.isBlank() || username == null || username.isBlank()) {
            userMgmtStatusLabel.setText("Full name and username cannot be empty.");
            return;
        }

        try {
            if (userDAO.updateUser(editingUserId, username, password, role, fullName)) {
                int updatedId = editingUserId;
                handleClearUserForm();
                loadAllData();
                userMgmtStatusLabel.setText("Updated user #" + updatedId + ".");
            } else {
                userMgmtStatusLabel.setText("No user row was updated.");
            }
        } catch (SQLException e) {
            userMgmtStatusLabel.setText("Database error updating user: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDeleteSelectedUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            userMgmtStatusLabel.setText("Select a user row first to delete.");
            return;
        }

        if (currentUser != null && selected.getUserId() == currentUser.getUserId()) {
            userMgmtStatusLabel.setText("You cannot delete the account you are currently logged in with.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete User");
        confirm.setHeaderText("Delete user '@" + selected.getUsername() + "'?");
        confirm.setContentText("This permanently removes the user account.");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            if (userDAO.deleteUser(selected.getUserId())) {
                if (editingUserId != null && editingUserId == selected.getUserId()) {
                    handleClearUserForm();
                }
                loadAllData();
                userMgmtStatusLabel.setText("Deleted user '@" + selected.getUsername() + "'.");
            } else {
                userMgmtStatusLabel.setText("No user row was deleted.");
            }
        } catch (SQLException e) {
            userMgmtStatusLabel.setText("Cannot delete user (may be linked to orders): " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleViewInvoiceItems() {
        Invoice selected = invoicesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            invoicesStatusLabel.setText("Select an invoice row first to view its items.");
            return;
        }

        try {
            List<OrderItem> items = orderDAO.getOrderItemsByOrderId(selected.getOrderId());
            selectedInvoiceItems.setAll(items);
            invoiceDetailsLabel.setText("ITEMS FOR INVOICE #" + selected.getInvoiceId()
                    + " (ORDER #" + selected.getOrderId() + ")");
            invoicesStatusLabel.setText("Loaded " + items.size() + " item(s) for Invoice #" + selected.getInvoiceId() + ".");
        } catch (SQLException e) {
            invoicesStatusLabel.setText("Error loading invoice items: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
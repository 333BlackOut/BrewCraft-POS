package controller;

import dao.MenuDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.MenuItem;
import model.User;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.List;

public class MenuBrowseController {

    private static final DecimalFormat PRICE_FORMAT = new DecimalFormat("#,##0.00");

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> categoryFilterCombo;

    @FXML
    private TableView<MenuItem> menuTable;

    @FXML
    private TableColumn<MenuItem, Integer> idColumn;

    @FXML
    private TableColumn<MenuItem, String> menuCategoryCol;

    @FXML
    private TableColumn<MenuItem, String> nameColumn;

    @FXML
    private TableColumn<MenuItem, BigDecimal> priceColumn;

    @FXML
    private TableColumn<MenuItem, String> statusColumn;

    @FXML
    private Label statusLabel;

    private final MenuDAO menuDAO = new MenuDAO();
    private final ObservableList<MenuItem> masterData = FXCollections.observableArrayList();
    private FilteredList<MenuItem> filteredMenu;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("itemId"));
        menuCategoryCol.setCellValueFactory(c ->
                new SimpleStringProperty(formatCategoryLabel(c.getValue().getCategoryId())));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal price, boolean empty) {
                super.updateItem(price, empty);
                setText((empty || price == null) ? null : "₹ " + PRICE_FORMAT.format(price));
            }
        });
        statusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().isAvailable() ? "Available" : "Sold Out"));

        filteredMenu = new FilteredList<>(masterData, p -> true);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyMenuFilters());
        if (categoryFilterCombo != null) {
            categoryFilterCombo.valueProperty().addListener((obs, oldVal, newVal) -> applyMenuFilters());
        }

        menuTable.setItems(filteredMenu);
        loadMenuItems();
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
        for (MenuItem item : masterData) {
            String label = formatCategoryLabel(item.getCategoryId());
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

    private void applyMenuFilters() {
        if (filteredMenu == null) return;

        String query = (searchField.getText() == null)
                ? ""
                : searchField.getText().trim().toLowerCase();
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

    private void loadMenuItems() {
        try {
            List<MenuItem> items = menuDAO.getAllMenuItems();
            masterData.setAll(items);
            refreshCategoryFilterOptions();
            applyMenuFilters();
            statusLabel.setText(items.size() + " item(s) on today's menu");
        } catch (SQLException e) {
            statusLabel.setText("Unable to load menu: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRefresh() {
        loadMenuItems();
    }

    @FXML
    private void handleOpenLogin() {
        try {
            URL fxmlUrl = getClass().getResource("/view/LoginView.fxml");
            if (fxmlUrl == null) {
                statusLabel.setText("Cannot find /view/LoginView.fxml");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent loginRoot = loader.load();
            LoginController loginController = loader.getController();

            Stage menuStage = (Stage) menuTable.getScene().getWindow();
            Stage loginStage = new Stage();
            loginStage.setTitle("BrewCraft — Staff & Admin Sign In");
            loginStage.setScene(new Scene(loginRoot));
            loginStage.initOwner(menuStage);
            loginStage.initModality(Modality.WINDOW_MODAL);
            loginStage.setResizable(false);
            loginStage.showAndWait();

            User authenticatedUser = loginController.getAuthenticatedUser();
            if (authenticatedUser != null) {
                openWorkspaceForUser(authenticatedUser, menuStage);
            }
        } catch (IOException e) {
            statusLabel.setText("Unable to open login window: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void openWorkspaceForUser(User user, Stage menuStage) {
        try {
            URL fxmlUrl = getClass().getResource("/view/MainPosView.fxml");
            if (fxmlUrl == null) {
                statusLabel.setText("Cannot find /view/MainPosView.fxml");
                return;
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent posRoot = loader.load();
            MainPosController posController = loader.getController();
            posController.setCurrentUser(user);

            menuStage.close();

            Stage posStage = new Stage();
            posStage.setTitle("BrewCraft POS — " + user.getFullName() + " (" + user.getRole() + ")");
            posStage.setScene(new Scene(posRoot));
            posStage.setMaximized(true);
            posStage.show();
        } catch (IOException e) {
            statusLabel.setText("Failed to open POS terminal: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
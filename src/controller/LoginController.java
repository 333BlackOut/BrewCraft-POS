package controller;

import dao.UserDAO;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.User;

import java.sql.SQLException;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label statusLabel;

    private final UserDAO userDAO = new UserDAO();
    private User authenticatedUser;

    public User getAuthenticatedUser() {
        return authenticatedUser;
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            statusLabel.setStyle("-fx-text-fill: #e07a5f;");
            statusLabel.setText("Please enter both username and password.");
            return;
        }

        try {
            User user = userDAO.authenticate(username.trim(), password);
            if (user != null) {
                this.authenticatedUser = user;
                Stage stage = (Stage) usernameField.getScene().getWindow();
                stage.close();
            } else {
                statusLabel.setStyle("-fx-text-fill: #e07a5f;");
                statusLabel.setText("Invalid username or password.");
            }
        } catch (SQLException e) {
            statusLabel.setStyle("-fx-text-fill: #e07a5f;");
            statusLabel.setText("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
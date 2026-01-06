package com.example.gestionstock.controllers;

import com.example.gestionstock.model.User;
import com.example.gestionstock.services.ActivityLogService;
import com.example.gestionstock.services.UserService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.Objects;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final UserService userService = new UserService();
    private final ActivityLogService activityLogService = new ActivityLogService();

    @FXML
    private void onLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        // Clear previous error
        errorLabel.setVisible(false);

        // Validate input fields
        if (username == null || username.isBlank()) {
            showError("Username required");
            return;
        }
        if (password == null || password.isBlank()) {
            showError("Password required");
            return;
        }

        // Authenticate user using UserService
        User user = userService.authenticate(username, password);

        if (user == null) {
            showError("Invalid credentials");
            return;
        }

        // Log successful login
        activityLogService.logUserLogin(user.getId(), user.getUsername());

        try {
            // Determine which dashboard to load based on role
            String fxml = user.getRole().equalsIgnoreCase("ADMIN")
                    ? "/fxml/admin_dashboard.fxml"
                    : "/fxml/employee_dashboard.fxml";

            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource(fxml)));
            Scene scene = new Scene(loader.load());

            Object controller = loader.getController();

            // Pass the user session to the dashboard
            if (controller instanceof AdminDashboardController) {
                ((AdminDashboardController) controller).setCurrentUser(user);
            } else if (controller instanceof EmployeeDashboardController) {
                ((EmployeeDashboardController) controller).setCurrentUser(user);
            }

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("StockPro - " + user.getRole() + " Dashboard");
            stage.centerOnScreen();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Login failed: " + e.getMessage());
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
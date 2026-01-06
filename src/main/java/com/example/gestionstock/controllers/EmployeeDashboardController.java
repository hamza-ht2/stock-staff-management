package com.example.gestionstock.controllers;

import com.example.gestionstock.model.Notification;
import com.example.gestionstock.model.User;
import com.example.gestionstock.services.ActivityLogService;
import com.example.gestionstock.services.NotificationService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EmployeeDashboardController {

    private static final Logger LOGGER = Logger.getLogger(EmployeeDashboardController.class.getName());

    @FXML private Label welcomeLabel;
    @FXML private Label unreadCountLabel;
    @FXML private TableView<Notification> notificationTable;
    @FXML private TableColumn<Notification, String> msgColumn;
    @FXML private TableColumn<Notification, LocalDateTime> dateColumn;
    @FXML private TableColumn<Notification, Boolean> readColumn;

    private final NotificationService notificationService = new NotificationService();
    private final ActivityLogService activityLogService = new ActivityLogService();

    private User currentUser;

    @FXML
    public void initialize() {
        msgColumn.setCellValueFactory(new PropertyValueFactory<>("message"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        // Optional: Add read status column if you have it in your FXML
        if (readColumn != null) {
            readColumn.setCellValueFactory(new PropertyValueFactory<>("read"));
        }
    }

    public void setCurrentUser(User u) {
        this.currentUser = u;
        if (u != null) {
            welcomeLabel.setText("Welcome, " + u.getUsername());
            loadNotifications();
        }
    }

    private void loadNotifications() {
        if (currentUser == null) return;

        new Thread(() -> {
            try {
                // Get all notifications for the user
                List<Notification> allNotifications = notificationService.getUserNotifications(currentUser.getId());

                // Get unread count
                int unreadCount = notificationService.getUnreadCount(currentUser.getId());

                Platform.runLater(() -> {
                    if (notificationTable != null) {
                        notificationTable.setItems(FXCollections.observableArrayList(allNotifications));
                    }

                    // Update unread count label if it exists
                    if (unreadCountLabel != null) {
                        unreadCountLabel.setText(String.valueOf(unreadCount));
                    }
                });
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Failed to load notifications", e);
                Platform.runLater(() -> showError("Load Error", "Failed to load notifications: " + e.getMessage()));
            }
        }).start();
    }

    @FXML
    void openProducts() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/product_view.fxml"));
            Parent root = loader.load();

            ProductController controller = loader.getController();
            controller.setCurrentUser(currentUser);
            controller.initializeData();

            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("StockPro - Products");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Could not open Products view", e);
            showError("Navigation Error", "Could not open Products view.");
        }
    }

    @FXML
    void logout() {
        try {
            // Log the logout activity
            if (currentUser != null) {
                activityLogService.logUserLogout(currentUser.getId(), currentUser.getUsername());
            }

            String fxmlPath = "/fxml/login.fxml";
            var resource = getClass().getResource(fxmlPath);

            if (resource == null) {
                // Fallback attempt if you named it login_view.fxml
                fxmlPath = "/fxml/login_view.fxml";
                resource = getClass().getResource(fxmlPath);
            }

            if (resource == null) {
                throw new RuntimeException("Could not find login FXML file in /fxml/");
            }

            Parent root = FXMLLoader.load(resource);
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("StockPro - Login");
            stage.centerOnScreen();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Logout failed", e);
            showError("Logout Error", "Logout failed: FXML file not found.");
        }
    }

    @FXML
    void refreshNotifications() {
        loadNotifications();
    }

    @FXML
    void filterUnread() {
        if (currentUser == null) return;

        new Thread(() -> {
            try {
                List<Notification> unreadNotifications = notificationService.getUnreadNotifications(currentUser.getId());

                Platform.runLater(() -> {
                    if (notificationTable != null) {
                        notificationTable.setItems(FXCollections.observableArrayList(unreadNotifications));
                    }
                });
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Failed to filter notifications", e);
            }
        }).start();
    }

    @FXML
    void showAllNotifications() {
        loadNotifications();
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
package com.example.gestionstock.controllers;

import com.example.gestionstock.model.ActivityLog;
import com.example.gestionstock.model.Product;
import com.example.gestionstock.model.Employee;
import com.example.gestionstock.model.Notification;
import com.example.gestionstock.model.User;
import com.example.gestionstock.services.ActivityLogService;
import com.example.gestionstock.services.EmployeeService;
import com.example.gestionstock.services.NotificationService;
import com.example.gestionstock.services.ProductService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.time.LocalDateTime;
import java.util.List;

public class AdminDashboardController {

    @FXML private Label totalProductsLabel;
    @FXML private Label totalEmployeesLabel;
    @FXML private Label lowStockLabel;

    @FXML private TableView<ActivityLog> logTable;
    @FXML private TableColumn<ActivityLog, Integer> idColumn;
    @FXML private TableColumn<ActivityLog, Integer> userIdColumn;
    @FXML private TableColumn<ActivityLog, String> actionColumn;
    @FXML private TableColumn<ActivityLog, String> targetTypeColumn;
    @FXML private TableColumn<ActivityLog, String> detailsColumn;
    @FXML private TableColumn<ActivityLog, LocalDateTime> createdAtColumn;

    @FXML private ComboBox<Employee> employeeComboBox;
    @FXML private TextField notificationMessageField;

    private final ProductService productService = new ProductService();
    private final ActivityLogService activityLogService = new ActivityLogService();
    private final EmployeeService employeeService = new EmployeeService();
    private final NotificationService notificationService = new NotificationService();

    private User currentUser;

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("userId"));
        actionColumn.setCellValueFactory(new PropertyValueFactory<>("action"));
        targetTypeColumn.setCellValueFactory(new PropertyValueFactory<>("targetType"));
        detailsColumn.setCellValueFactory(new PropertyValueFactory<>("details"));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        setupEmployeeComboBox();
    }

    private void setupEmployeeComboBox() {
        if (employeeComboBox != null) {
            employeeComboBox.setConverter(new StringConverter<Employee>() {
                @Override
                public String toString(Employee employee) {
                    return (employee == null) ? "" : employee.getName();
                }

                @Override
                public Employee fromString(String string) {
                    return null;
                }
            });
        }
    }

    public void setCurrentUser(User u) {
        this.currentUser = u;
        refreshDashboardData();
    }

    private void refreshDashboardData() {
        new Thread(() -> {
            try {
                // Fetch data using services
                List<Product> products = productService.getAllProducts();
                List<Employee> employees = employeeService.getAllEmployees();
                List<ActivityLog> logs = activityLogService.getAllLogs();

                // Use service method to get low stock products
                List<Product> lowStockProducts = productService.getLowStockProducts(5);

                Platform.runLater(() -> {
                    totalProductsLabel.setText(String.valueOf(products.size()));
                    totalEmployeesLabel.setText(String.valueOf(employees.size()));
                    lowStockLabel.setText(String.valueOf(lowStockProducts.size()));
                    logTable.setItems(FXCollections.observableArrayList(logs));

                    if (employeeComboBox != null) {
                        employeeComboBox.setItems(FXCollections.observableArrayList(employees));
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> showError("Data Error", "Failed to load dashboard data: " + e.getMessage()));
            }
        }).start();
    }

    @FXML
    void handleSendNotification() {
        Employee selectedEmployee = employeeComboBox.getValue();
        String message = notificationMessageField.getText();

        if (selectedEmployee == null) {
            showWarning("Selection Required", "Please select an employee.");
            return;
        }

        if (message == null || message.trim().isEmpty()) {
            showWarning("Message Required", "Please type a message.");
            return;
        }

        int targetUserId = selectedEmployee.getUserId();

        // Check if employee has a linked user account
        if (targetUserId == 0) {
            showError("No User Account", "Selected employee has no linked User account.");
            return;
        }

        System.out.println("ADMIN: Sending message to Employee " + selectedEmployee.getName() + " with User ID: " + targetUserId);

        try {
            // Use NotificationService to create notification
            boolean success = notificationService.createNotification(
                    targetUserId,
                    message,
                    NotificationService.TYPE_INFO
            );

            if (success) {
                notificationMessageField.clear();

                // Log the activity
                if (currentUser != null) {
                    activityLogService.logActivity(
                            currentUser.getId(),
                            "SEND_NOTIFICATION",
                            "EMPLOYEE",
                            selectedEmployee.getId(),
                            "Sent notification to " + selectedEmployee.getName()
                    );
                }

                showSuccess("Notification sent successfully to " + selectedEmployee.getName() + "!");
            } else {
                showError("Send Failed", "Failed to send notification. Please try again.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Database Error", "Error sending notification: " + e.getMessage());
        }
    }

    @FXML
    void openProducts() {
        ProductController.open(currentUser);
    }

    @FXML
    void openEmployees() {
        EmployeeController.open(currentUser);
    }

    @FXML
    void logout(ActionEvent event) {
        try {
            // Log the logout activity
            if (currentUser != null) {
                activityLogService.logUserLogout(currentUser.getId(), currentUser.getUsername());
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("StockPro - Login");
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Logout Error", "Failed to logout: " + e.getMessage());
        }
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showWarning(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
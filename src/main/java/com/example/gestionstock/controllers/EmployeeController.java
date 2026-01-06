package com.example.gestionstock.controllers;

import com.example.gestionstock.model.Employee;
import com.example.gestionstock.model.User;
import com.example.gestionstock.services.ActivityLogService;
import com.example.gestionstock.services.EmployeeService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.geometry.Insets;

import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EmployeeController {

    private static final Logger LOGGER = Logger.getLogger(EmployeeController.class.getName());

    @FXML private TableView<Employee> employeeTable;

    private static User currentUserStatic;

    private final EmployeeService employeeService = new EmployeeService();
    private final ActivityLogService activityLogService = new ActivityLogService();

    private final ObservableList<Employee> employees = FXCollections.observableArrayList();

    public static void open(User user) {
        try {
            currentUserStatic = user;
            FXMLLoader loader = new FXMLLoader(EmployeeController.class.getResource("/fxml/employee_view.fxml"));
            Parent root = loader.load();

            EmployeeController controller = loader.getController();
            controller.initializeData();

            Stage stage = (Stage) Window.getWindows().stream()
                    .filter(Window::isShowing)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No window found"));

            stage.setScene(new Scene(root));
            stage.setTitle("StockPro - Employee Management");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to open Employee View", e);
        }
    }

    public void initializeData() {
        loadEmployees();
    }

    private void loadEmployees() {
        List<Employee> list = employeeService.getAllEmployees();
        employees.setAll(list);
        employeeTable.setItems(employees);
    }

    @FXML
    void onNew() {
        Employee e = showEditDialog(null);
        if (e != null) {
            boolean ok = employeeService.addEmployee(e);
            if (ok) {
                loadEmployees();
                if (currentUserStatic != null) {
                    activityLogService.logEmployeeCreated(
                            currentUserStatic.getId(),
                            e.getId(),
                            e.getName()
                    );
                }
                showSuccess("Employee created successfully!");
            } else {
                showError("Validation Error", "Could not save employee. Please check that all fields are valid.");
            }
        }
    }

    @FXML
    void onEdit() {
        Employee sel = employeeTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showError("Selection Error", "Please select an employee to edit.");
            return;
        }

        Employee updated = showEditDialog(sel);
        if (updated != null) {
            boolean ok = employeeService.updateEmployee(updated);
            if (ok) {
                loadEmployees();
                if (currentUserStatic != null) {
                    activityLogService.logEmployeeUpdated(
                            currentUserStatic.getId(),
                            updated.getId(),
                            updated.getName()
                    );
                }
                showSuccess("Employee updated successfully!");
            } else {
                showError("Validation Error", "Could not update employee. Please check that all fields are valid.");
            }
        }
    }

    @FXML
    void onDelete() {
        Employee sel = employeeTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showError("Selection Error", "Please select an employee to delete.");
            return;
        }

        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete employee " + sel.getName() + "?",
                ButtonType.YES,
                ButtonType.NO
        );
        Optional<ButtonType> res = confirm.showAndWait();

        if (res.isPresent() && res.get() == ButtonType.YES) {
            boolean ok = employeeService.deleteEmployee(sel.getId());
            if (ok) {
                employees.remove(sel);
                if (currentUserStatic != null) {
                    activityLogService.logEmployeeDeleted(
                            currentUserStatic.getId(),
                            sel.getId(),
                            sel.getName()
                    );
                }
                showSuccess("Employee deleted successfully!");
            } else {
                showError("Database Error", "Could not delete employee.");
            }
        }
    }

    @FXML
    void onBack() {
        try {
            String fxml = (currentUserStatic != null && currentUserStatic.getRole().equalsIgnoreCase("ADMIN"))
                    ? "/fxml/admin_dashboard.fxml" : "/fxml/employee_dashboard.fxml";

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();

            Object controller = loader.getController();
            if (controller instanceof AdminDashboardController adminCtrl) {
                adminCtrl.setCurrentUser(currentUserStatic);
            } else if (controller instanceof EmployeeDashboardController empCtrl) {
                empCtrl.setCurrentUser(currentUserStatic);
            }

            Stage stage = (Stage) employeeTable.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Back navigation failed", e);
        }
    }

    private Employee showEditDialog(Employee e) {
        Dialog<Employee> dlg = new Dialog<>();
        dlg.setTitle(e == null ? "New Employee" : "Edit Employee");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        TextField emailField = new TextField();
        TextField positionField = new TextField();

        if (e != null) {
            nameField.setText(e.getName());
            emailField.setText(e.getEmail());
            positionField.setText(e.getPosition());
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Position:"), 0, 2);
        grid.add(positionField, 1, 2);

        dlg.getDialogPane().setContent(grid);

        dlg.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                // Basic validation before returning
                if (nameField.getText().isBlank()) {
                    showError("Validation Error", "Employee name cannot be empty.");
                    return null;
                }
                if (emailField.getText().isBlank()) {
                    showError("Validation Error", "Employee email cannot be empty.");
                    return null;
                }
                if (positionField.getText().isBlank()) {
                    showError("Validation Error", "Employee position cannot be empty.");
                    return null;
                }

                Employee emp = (e == null) ? new Employee() : e;
                emp.setName(nameField.getText());
                emp.setEmail(emailField.getText());
                emp.setPosition(positionField.getText());
                return emp;
            }
            return null;
        });

        return dlg.showAndWait().orElse(null);
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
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
package com.example.gestionstock.controllers;

import com.example.gestionstock.model.Product;
import com.example.gestionstock.model.Category;
import com.example.gestionstock.model.User;
import com.example.gestionstock.services.ActivityLogService;
import com.example.gestionstock.services.CategoryService;
import com.example.gestionstock.services.ProductService;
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
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ProductController {

    private static final Logger LOGGER = Logger.getLogger(ProductController.class.getName());

    @FXML private TableView<Product> productTable;
    @FXML private TextField searchField;

    private static User currentUserStatic;
    private final ProductService productService = new ProductService();
    private final CategoryService categoryService = new CategoryService();
    private final ActivityLogService activityLogService = new ActivityLogService();

    private final ObservableList<Product> products = FXCollections.observableArrayList();

    public void setCurrentUser(User user) {
        currentUserStatic = user;
    }

    public static void open(User user) {
        try {
            currentUserStatic = user;
            FXMLLoader loader = new FXMLLoader(ProductController.class.getResource("/fxml/product_view.fxml"));
            Parent root = loader.load();
            ProductController controller = loader.getController();

            controller.setCurrentUser(user);
            controller.initializeData();

            Stage stage = (Stage) Window.getWindows().filtered(Window::isShowing).getFirst();
            stage.setScene(new Scene(root));
            stage.setTitle("JavaFX - Products Management");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to open Product View", e);
        }
    }

    public void initializeData() {
        loadProducts();
        productTable.setItems(products);
    }

    private void loadProducts() {
        List<Product> list = productService.getAllProducts();
        products.setAll(list);
    }

    @FXML
    void onSearch() {
        String q = searchField.getText();
        if (q == null || q.isBlank()) {
            loadProducts();
        } else {
            products.setAll(productService.searchProducts(q));
        }
    }

    @FXML
    void onNew() {
        Product p = showEditDialog(null);
        if (p != null) {
            if (currentUserStatic != null) {
                p.setCreatedBy(currentUserStatic.getId());
            }

            boolean ok = productService.addProduct(p);
            if (ok) {
                loadProducts();
                if (currentUserStatic != null) {
                    activityLogService.logProductCreated(
                            currentUserStatic.getId(),
                            p.getId(),
                            p.getName()
                    );
                }
                showSuccess("Product created successfully!");
            } else {
                showError("Database Error", "Could not save product. Check if the category exists.");
            }
        }
    }

    @FXML
    void onEdit() {
        Product sel = productTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showError("Selection Error", "Please select a product to edit.");
            return;
        }

        Product updated = showEditDialog(sel);
        if (updated != null) {
            boolean ok = productService.updateProduct(updated);
            if (ok) {
                loadProducts();
                if (currentUserStatic != null) {
                    activityLogService.logProductUpdated(
                            currentUserStatic.getId(),
                            updated.getId(),
                            updated.getName()
                    );
                }
                showSuccess("Product updated successfully!");
            } else {
                showError("Database Error", "Could not update product.");
            }
        }
    }

    @FXML
    void onDelete() {
        Product sel = productTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showError("Selection Error", "Please select a product to delete.");
            return;
        }

        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete product " + sel.getName() + "?",
                ButtonType.YES,
                ButtonType.NO
        );
        Optional<ButtonType> res = confirm.showAndWait();

        if (res.isPresent() && res.get() == ButtonType.YES) {
            boolean ok = productService.deleteProduct(sel.getId());
            if (ok) {
                products.remove(sel);
                if (currentUserStatic != null) {
                    activityLogService.logProductDeleted(
                            currentUserStatic.getId(),
                            sel.getId(),
                            sel.getName()
                    );
                }
                showSuccess("Product deleted successfully!");
            } else {
                showError("Database Error", "Could not delete product.");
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
            if (controller instanceof AdminDashboardController) {
                ((AdminDashboardController) controller).setCurrentUser(currentUserStatic);
            } else if (controller instanceof EmployeeDashboardController) {
                ((EmployeeDashboardController) controller).setCurrentUser(currentUserStatic);
            }

            Stage stage = (Stage) productTable.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error returning to dashboard", e);
        }
    }

    private Product showEditDialog(Product p) {
        Dialog<Product> dlg = new Dialog<>();
        dlg.setTitle(p == null ? "New Product" : "Edit Product");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        TextField priceField = new TextField();
        TextField discountField = new TextField();
        TextField stockField = new TextField();

        ComboBox<Category> categoryCombo = new ComboBox<>();
        categoryCombo.setItems(FXCollections.observableArrayList(categoryService.getAllCategories()));
        categoryCombo.setPromptText("Select a Category");
        categoryCombo.setMaxWidth(Double.MAX_VALUE);

        categoryCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Category category) {
                return (category == null) ? "" : category.getName();
            }
            @Override
            public Category fromString(String string) {
                return null;
            }
        });

        if (p != null) {
            nameField.setText(p.getName());
            priceField.setText(p.getPrice() == null ? "0" : p.getPrice().toString());
            discountField.setText(String.valueOf(p.getDiscount()));
            stockField.setText(String.valueOf(p.getStock()));

            categoryCombo.getItems().stream()
                    .filter(c -> c.getId() == p.getCategoryId())
                    .findFirst()
                    .ifPresent(categoryCombo::setValue);
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Price:"), 0, 1);
        grid.add(priceField, 1, 1);
        grid.add(new Label("Discount %:"), 0, 2);
        grid.add(discountField, 1, 2);
        grid.add(new Label("Stock:"), 0, 3);
        grid.add(stockField, 1, 3);
        grid.add(new Label("Category:"), 0, 4);
        grid.add(categoryCombo, 1, 4);

        dlg.getDialogPane().setContent(grid);

        dlg.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                if (categoryCombo.getValue() == null) {
                    showError("Validation Error", "A category must be selected.");
                    return null;
                }
                if (nameField.getText().isBlank()) {
                    showError("Validation Error", "Product name cannot be empty.");
                    return null;
                }

                Product prod = (p == null) ? new Product() : p;
                prod.setName(nameField.getText());
                prod.setCategoryId(categoryCombo.getValue().getId());

                try {
                    prod.setPrice(new BigDecimal(priceField.getText()));
                } catch (Exception ex) { prod.setPrice(BigDecimal.ZERO); }

                try {
                    prod.setDiscount(Double.parseDouble(discountField.getText()));
                } catch (Exception ex) { prod.setDiscount(0.0); }

                try {
                    prod.setStock(Integer.parseInt(stockField.getText()));
                } catch (Exception ex) { prod.setStock(0); }

                return prod;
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
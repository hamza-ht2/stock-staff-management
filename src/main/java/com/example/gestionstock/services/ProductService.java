package com.example.gestionstock.services;

import com.example.gestionstock.dao.ProductDAO;
import com.example.gestionstock.model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class ProductService {

    private final ProductDAO productDAO;

    public ProductService() {
        this.productDAO = new ProductDAO();
    }

    /**
     * Get all products
     * @return List of all products
     */
    public List<Product> getAllProducts() {
        return productDAO.findAll();
    }

    /**
     * Add a new product with validation
     * @param product the product to add
     * @return true if added successfully, false otherwise
     */
    public boolean addProduct(Product product) {
        if (!validateProduct(product)) {
            return false;
        }
        return productDAO.insert(product);
    }

    /**
     * Update an existing product with validation
     * @param product the product to update
     * @return true if updated successfully, false otherwise
     */
    public boolean updateProduct(Product product) {
        if (product.getId() <= 0) {
            System.err.println("Invalid product ID for update");
            return false;
        }
        if (!validateProduct(product)) {
            return false;
        }
        return productDAO.update(product);
    }

    /**
     * Delete a product by ID
     * @param id the product ID
     * @return true if deleted successfully, false otherwise
     */
    public boolean deleteProduct(int id) {
        if (id <= 0) {
            System.err.println("Invalid product ID for deletion");
            return false;
        }
        return productDAO.delete(id);
    }

    /**
     * Search products by name or category
     * @param query the search query
     * @return List of products matching the query
     */
    public List<Product> searchProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllProducts();
        }
        return productDAO.search(query.trim());
    }

    /**
     * Get products by category
     * @param categoryId the category ID
     * @return List of products in the specified category
     */
    public List<Product> getProductsByCategory(int categoryId) {
        return getAllProducts().stream()
                .filter(p -> p.getCategoryId() == categoryId)
                .collect(Collectors.toList());
    }

    /**
     * Get low stock products (stock <= threshold)
     * @param threshold the stock threshold
     * @return List of products with low stock
     */
    public List<Product> getLowStockProducts(int threshold) {
        return getAllProducts().stream()
                .filter(p -> p.getStock() <= threshold)
                .collect(Collectors.toList());
    }

    /**
     * Get out of stock products
     * @return List of products with zero stock
     */
    public List<Product> getOutOfStockProducts() {
        return getLowStockProducts(0);
    }

    /**
     * Calculate final price after discount
     * @param product the product
     * @return final price after applying discount
     */
    public BigDecimal calculateFinalPrice(Product product) {
        if (product == null || product.getPrice() == null) {
            return BigDecimal.ZERO;
        }

        if (product.getDiscount() <= 0) {
            return product.getPrice();
        }

        BigDecimal discountAmount = product.getPrice()
                .multiply(BigDecimal.valueOf(product.getDiscount() / 100));
        return product.getPrice().subtract(discountAmount);
    }

    /**
     * Update product stock
     * @param productId the product ID
     * @param newStock the new stock quantity
     * @return true if updated successfully
     */
    public boolean updateStock(int productId, int newStock) {
        if (newStock < 0) {
            System.err.println("Stock cannot be negative");
            return false;
        }

        List<Product> products = getAllProducts();
        Product product = products.stream()
                .filter(p -> p.getId() == productId)
                .findFirst()
                .orElse(null);

        if (product == null) {
            System.err.println("Product not found");
            return false;
        }

        product.setStock(newStock);
        return productDAO.update(product);
    }

    /**
     * Check if product is available for purchase
     * @param product the product to check
     * @param quantity the desired quantity
     * @return true if product has sufficient stock
     */
    public boolean isAvailable(Product product, int quantity) {
        return product != null && product.getStock() >= quantity && quantity > 0;
    }

    /**
     * Get total inventory value
     * @return total value of all products in stock
     */
    public BigDecimal getTotalInventoryValue() {
        return getAllProducts().stream()
                .map(p -> p.getPrice().multiply(BigDecimal.valueOf(p.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Validate product data
     * @param product the product to validate
     * @return true if valid, false otherwise
     */
    private boolean validateProduct(Product product) {
        if (product == null) {
            System.err.println("Product cannot be null");
            return false;
        }

        if (product.getName() == null || product.getName().trim().isEmpty()) {
            System.err.println("Product name is required");
            return false;
        }

        if (product.getName().trim().length() < 2) {
            System.err.println("Product name must be at least 2 characters");
            return false;
        }

        if (product.getCategoryId() <= 0) {
            System.err.println("Valid category is required");
            return false;
        }

        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            System.err.println("Price must be zero or positive");
            return false;
        }

        if (product.getDiscount() < 0 || product.getDiscount() > 100) {
            System.err.println("Discount must be between 0 and 100");
            return false;
        }

        if (product.getStock() < 0) {
            System.err.println("Stock cannot be negative");
            return false;
        }

        if (product.getCreatedBy() <= 0) {
            System.err.println("Created by user ID is required");
            return false;
        }

        return true;
    }
}
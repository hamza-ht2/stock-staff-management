package com.example.gestionstock.services;

import com.example.gestionstock.dao.CategoryDAO;
import com.example.gestionstock.model.Category;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CategoryService {

    private final CategoryDAO categoryDAO;

    public CategoryService() {
        this.categoryDAO = new CategoryDAO();
    }

    /**
     * Get all categories
     * @return List of all categories
     */
    public List<Category> getAllCategories() {
        return categoryDAO.findAll();
    }

    /**
     * Find a category by ID
     * @param id the category ID
     * @return Category object if found, null otherwise
     */
    public Category getCategoryById(int id) {
        if (id <= 0) {
            System.err.println("Invalid category ID");
            return null;
        }
        return categoryDAO.findById(id);
    }

    /**
     * Get category name by ID
     * @param id the category ID
     * @return category name or "Unknown" if not found
     */
    public String getCategoryName(int id) {
        Category category = getCategoryById(id);
        return category != null ? category.getName() : "Unknown";
    }

    /**
     * Get all parent categories (categories without a parent)
     * @return List of parent categories
     */
    public List<Category> getParentCategories() {
        return getAllCategories().stream()
                .filter(c -> c.getParent() == null || c.getParent().trim().isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * Get subcategories for a specific parent
     * @param parentName the parent category name
     * @return List of subcategories
     */
    public List<Category> getSubcategories(String parentName) {
        if (parentName == null || parentName.trim().isEmpty()) {
            return new ArrayList<>();
        }

        return getAllCategories().stream()
                .filter(c -> parentName.equalsIgnoreCase(c.getParent()))
                .collect(Collectors.toList());
    }

    /**
     * Check if a category exists by ID
     * @param id the category ID
     * @return true if category exists, false otherwise
     */
    public boolean categoryExists(int id) {
        return getCategoryById(id) != null;
    }

    /**
     * Search categories by name
     * @param searchTerm the search term
     * @return List of categories matching the search term
     */
    public List<Category> searchCategories(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllCategories();
        }

        String lowerSearch = searchTerm.toLowerCase().trim();
        return getAllCategories().stream()
                .filter(c -> c.getName().toLowerCase().contains(lowerSearch))
                .collect(Collectors.toList());
    }

    /**
     * Check if a category is a parent category
     * @param category the category to check
     * @return true if it's a parent category (no parent)
     */
    public boolean isParentCategory(Category category) {
        return category != null &&
                (category.getParent() == null || category.getParent().trim().isEmpty());
    }

    /**
     * Get the full hierarchy path for a category
     * @param category the category
     * @return formatted string like "Parent > Child" or just "Category"
     */
    public String getCategoryPath(Category category) {
        if (category == null) {
            return "Unknown";
        }

        if (isParentCategory(category)) {
            return category.getName();
        }

        return category.getParent() + " > " + category.getName();
    }

    /**
     * Get count of products in each category
     * Note: This would require ProductDAO, so it's a placeholder
     * You can implement this later when integrating with ProductService
     */
    public int getProductCount(int categoryId) {
        // This could be implemented by injecting ProductService
        // For now, returning -1 to indicate not implemented
        return -1;
    }
}
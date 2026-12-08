
package com.rentora.util;

import com.rentora.dao.CategoryDAO;
import com.rentora.model.Category;

import java.util.List;

public class TestCategoryDAO {

    public static void main(String[] args) {

        CategoryDAO categoryDAO = new CategoryDAO();

        // 1. Get all active categories
        List<Category> activeCategories = categoryDAO.getAllActiveCategories();

        System.out.println("\n1. ACTIVE CATEGORIES:");

        for (Category category : activeCategories) {
            System.out.println(
                    category.getCategoryId() + " - " +
                            category.getCategoryName());
        }

        // 2. Get all categories
        List<Category> allCategories = categoryDAO.getAllCategories();

        System.out.println("\n2. TOTAL CATEGORIES: "
                + allCategories.size());

        // 3. Get category by ID
        Category category = categoryDAO.getCategoryById(1);

        if (category != null) {
            System.out.println("\n3. CATEGORY FOUND: "
                    + category.getCategoryName());
        }

        // 4. Add a temporary category
        Category newCategory = new Category();

        newCategory.setCategoryName("Test Category");
        newCategory.setDescription("Temporary testing category");
        newCategory.setStatus("ACTIVE");

        boolean added = categoryDAO.addCategory(newCategory);

        System.out.println("\n4. CATEGORY ADD: "
                + (added ? "Successful" : "Failed"));

        // 5. Find the newly added category
        List<Category> updatedCategories = categoryDAO.getAllCategories();

        int testCategoryId = -1;

        for (Category item : updatedCategories) {
            if ("Test Category".equals(item.getCategoryName())) {
                testCategoryId = item.getCategoryId();
                break;
            }
        }

        // 6. Update category details
        if (testCategoryId != -1) {

            Category testCategory = categoryDAO.getCategoryById(testCategoryId);

            testCategory.setCategoryName("Updated Test Category");
            testCategory.setDescription("Updated testing description");

            boolean updated = categoryDAO.updateCategory(testCategory);

            System.out.println("5. CATEGORY UPDATE: "
                    + (updated ? "Successful" : "Failed"));

            // 7. Deactivate category
            boolean deactivated = categoryDAO.updateCategoryStatus(
                    testCategoryId, "INACTIVE");

            System.out.println("6. CATEGORY DEACTIVATION: "
                    + (deactivated ? "Successful" : "Failed"));

            // 8. Delete temporary category
            boolean deleted = categoryDAO.deleteCategory(testCategoryId);

            System.out.println("7. CATEGORY DELETION: "
                    + (deleted ? "Successful" : "Failed"));

        } else {
            System.out.println(
                    "Could not find temporary category for further tests.");
        }
    }
}

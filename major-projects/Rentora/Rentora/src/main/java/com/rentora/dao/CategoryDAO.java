
package com.rentora.dao;

import com.rentora.model.Category;
import com.rentora.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    // 1. Add a new category
    public boolean addCategory(Category category) {

        String sql = "INSERT INTO categories " +
                "(category_name, description, status) " +
                "VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, category.getCategoryName());
            statement.setString(2, category.getDescription());
            statement.setString(3, category.getStatus());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // 2. Get category by ID
    public Category getCategoryById(int categoryId) {

        String sql = "SELECT * FROM categories WHERE category_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, categoryId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return mapCategory(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // 3. Get all active categories
    public List<Category> getAllActiveCategories() {

        List<Category> categories = new ArrayList<>();

        String sql = "SELECT * FROM categories " +
                "WHERE status = 'ACTIVE' ORDER BY category_id";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                categories.add(mapCategory(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return categories;
    }

    // 4. Get all categories
    public List<Category> getAllCategories() {

        List<Category> categories = new ArrayList<>();

        String sql = "SELECT * FROM categories ORDER BY category_id";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                categories.add(mapCategory(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return categories;
    }

    // 5. Update category details
    public boolean updateCategory(Category category) {

        String sql = "UPDATE categories SET " +
                "category_name = ?, description = ? " +
                "WHERE category_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, category.getCategoryName());
            statement.setString(2, category.getDescription());
            statement.setInt(3, category.getCategoryId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // 6. Activate or deactivate a category
    public boolean updateCategoryStatus(int categoryId, String status) {

        if (!"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
            return false;
        }

        String sql = "UPDATE categories SET status = ? " +
                "WHERE category_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, categoryId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // 7. Delete category only if no equipment uses it
    public boolean deleteCategory(int categoryId) {

        String checkSql = "SELECT COUNT(*) FROM equipment " +
                "WHERE category_id = ?";

        String deleteSql = "DELETE FROM categories WHERE category_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            // Check whether equipment exists in this category
            try (PreparedStatement checkStatement = connection.prepareStatement(checkSql)) {

                checkStatement.setInt(1, categoryId);

                try (ResultSet rs = checkStatement.executeQuery()) {

                    if (rs.next() && rs.getInt(1) > 0) {
                        System.out.println(
                                "Cannot delete category: equipment exists.");
                        return false;
                    }
                }
            }

            // Delete category if no equipment uses it
            try (PreparedStatement deleteStatement = connection.prepareStatement(deleteSql)) {

                deleteStatement.setInt(1, categoryId);

                return deleteStatement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // 8. Convert ResultSet into Category object
    private Category mapCategory(ResultSet rs) throws SQLException {

        Category category = new Category();

        category.setCategoryId(rs.getInt("category_id"));
        category.setCategoryName(rs.getString("category_name"));
        category.setDescription(rs.getString("description"));
        category.setStatus(rs.getString("status"));

        return category;
    }
}

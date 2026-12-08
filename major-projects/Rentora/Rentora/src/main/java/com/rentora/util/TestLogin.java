package com.rentora.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import com.rentora.dao.UserDAO;
import com.rentora.model.User;
import com.rentora.util.DBConnection;

public class TestLogin {

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAO();

        // Test customer login
        User user = userDAO.loginUser(
                "rohan@example.com",
                "Rohan@123");

        if (user != null) {
            System.out.println("Login successful!");
            System.out.println("Welcome, " + user.getFullName());
            System.out.println("Role: " + user.getRole());
        } else {
            System.out.println("Invalid email, password, or inactive account.");
        }
    }

    public boolean approveOwner(int userId) {

        String sql = "UPDATE users SET account_status = 'ACTIVE' "
                + "WHERE user_id = ? "
                + "AND role = 'OWNER' "
                + "AND account_status = 'PENDING'";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, userId);

            int rowsUpdated = ps.executeUpdate();

            return rowsUpdated > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}


package com.rentora.util;

import com.rentora.dao.UserDAO;
import com.rentora.model.User;

public class TestRegistration {

    public static void main(String[] args) {

        User user = new User();

        user.setFullName("Rohan Verma");
        user.setEmail("rohan@example.com");
        user.setPassword("Rohan@123");
        user.setPhone("9876543214");
        user.setRole("OWNER");

        UserDAO userDAO = new UserDAO();

        boolean result = userDAO.registerUser(user);

        if (result) {
            System.out.println("Owner registration successful!");
        } else {
            System.out.println("Owner registration failed!");
        }
    }
}

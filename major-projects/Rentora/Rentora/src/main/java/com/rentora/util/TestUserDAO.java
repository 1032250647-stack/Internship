
package com.rentora.util;

import com.rentora.dao.UserDAO;
import com.rentora.model.User;

public class TestUserDAO {

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAO();

        User user = userDAO.getUserByEmail("rahul@example.com");

        if (user != null) {

            System.out.println("User found!");

            System.out.println("ID: " + user.getUserId());
            System.out.println("Name: " + user.getFullName());
            System.out.println("Email: " + user.getEmail());
            System.out.println("Phone: " + user.getPhone());
            System.out.println("Role: " + user.getRole());
            System.out.println("Status: " + user.getAccountStatus());

        } else {
            System.out.println("User not found!");
        }
    }
}

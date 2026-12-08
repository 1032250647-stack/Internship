
package com.rentora.util;

import com.rentora.dao.UserDAO;

public class TestOwnerApproval {

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAO();

        // Rohan's user ID is 4? Check your database first.
        int ownerId = 5;

        boolean result = userDAO.approveOwner(ownerId);

        if (result) {
            System.out.println("Owner approved successfully!");
        } else {
            System.out.println("Owner approval failed!");
        }
    }
}

package com.college;

import com.college.dao.RegistrationDAO;

public class Main {

    public static void main(String[] args) {

        RegistrationDAO registrationDAO = new RegistrationDAO();

        System.out.println("--- Testing Duplicate Registration ---");

        boolean result = registrationDAO.registerStudent(1, 1);

        if (result) {
            System.out.println("Registration successful!");
        } else {
            System.out.println("Registration rejected!");
        }

        com.college.util.HibernateUtil.shutdown();
    }
}

package com.rentora.util;

import java.sql.Connection;

public class TestConnection {

    public static void main(String[] args) {

        Connection connection = DBConnection.getConnection();

        if (connection != null) {
            System.out.println("Rentora database is ready!");

            try {
                connection.close();
                System.out.println("Connection closed successfully!");
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Could not connect to Rentora database.");
        }
    }
}

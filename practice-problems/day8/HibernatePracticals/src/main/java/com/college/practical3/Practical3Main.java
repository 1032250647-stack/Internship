package com.college.practical3;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class Practical3Main {

    public static void main(String[] args) {

        // Load Practical 3 configuration
        Configuration cfg = new Configuration();
        cfg.configure("hibernate-practical3.cfg.xml");

        // Create SessionFactory
        SessionFactory factory = cfg.buildSessionFactory();

        // Open Session
        Session session = factory.openSession();

        System.out.println("Practical 3: Entity relationships mapped successfully!");

        // Close resources
        session.close();
        factory.close();
    }
}
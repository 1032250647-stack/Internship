package com.college.practical3;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class Practical3InsertMain {

    public static void main(String[] args) {

        Configuration cfg = new Configuration();
        cfg.configure("hibernate-practical3.cfg.xml");

        SessionFactory factory = cfg.buildSessionFactory();

        Session session = factory.openSession();

        Transaction transaction = session.beginTransaction();

        try {
            // Create a student
            Student student = new Student("Rahul", 20);

            // Create a course
            Course course = new Course("Java", 3);

            // Create a registration
            Registration registration = new Registration();

            // Connect registration with student and course
            student.addRegistration(registration);
            course.addRegistration(registration);

            // Save student and course
            session.persist(student);
            session.persist(course);

            transaction.commit();

            System.out.println("Student, Course and Registration saved successfully!");

        } catch (Exception e) {
            transaction.rollback();
            e.printStackTrace();

        } finally {
            session.close();
            factory.close();
        }
    }
}
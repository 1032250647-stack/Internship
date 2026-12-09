
package com.college.practical5;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class Practical5CreateReadMain {

    public static void main(String[] args) {

        Configuration cfg = new Configuration();
        cfg.configure("hibernate-practical5.cfg.xml");

        SessionFactory factory = cfg.buildSessionFactory();

        Session session = factory.openSession();

        Transaction transaction = session.beginTransaction();

        try {

            // CREATE operation
            Student student = new Student("Ananya", 21, "Pune");

            session.persist(student);

            transaction.commit();

            System.out.println("Student inserted successfully!");
            System.out.println("Generated Student ID: " + student.getId());

            // READ operation
            Student result = session.get(Student.class, student.getId());

            if (result != null) {
                System.out.println("\nStudent Details:");
                System.out.println("ID: " + result.getId());
                System.out.println("Name: " + result.getName());
                System.out.println("Age: " + result.getAge());
                System.out.println("City: " + result.getCity());
            }

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            e.printStackTrace();

        } finally {

            session.close();
            factory.close();
        }
    }
}

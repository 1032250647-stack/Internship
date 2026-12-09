package com.college.practical4;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class Practical4InsertMain {

    public static void main(String[] args) {

        Configuration cfg = new Configuration();
        cfg.configure("hibernate-practical4.cfg.xml");

        SessionFactory factory = cfg.buildSessionFactory();

        Session session = factory.openSession();
        Transaction transaction = session.beginTransaction();

        try {

            Student s1 = new Student("Rahul", 20, "Mumbai");
            Student s2 = new Student("Priya", 21, "Pune");
            Student s3 = new Student("Amit", 22, "Delhi");
            Student s4 = new Student("Sneha", 19, "Mumbai");

            session.persist(s1);
            session.persist(s2);
            session.persist(s3);
            session.persist(s4);

            transaction.commit();

            System.out.println("Student records inserted successfully!");

        } catch (Exception e) {

            transaction.rollback();
            e.printStackTrace();

        } finally {

            session.close();
            factory.close();
        }
    }
}

package com.college.practical5;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class Practical5UpdateMain {

    public static void main(String[] args) {

        Configuration cfg = new Configuration();
        cfg.configure("hibernate-practical5.cfg.xml");

        SessionFactory factory = cfg.buildSessionFactory();
        Session session = factory.openSession();

        Transaction transaction = session.beginTransaction();

        try {

            // Retrieve student with ID 1
            Student student = session.get(Student.class, 1);

            if (student != null) {

                student.setCity("Mumbai");

                transaction.commit();

                System.out.println("Student updated successfully!");

            } else {

                System.out.println("Student not found!");
                transaction.rollback();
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

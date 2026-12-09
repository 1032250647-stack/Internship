
package com.college.practical4;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class Practical4UpdateMain {

    public static void main(String[] args) {

        Configuration cfg = new Configuration();
        cfg.configure("hibernate-practical4.cfg.xml");

        SessionFactory factory = cfg.buildSessionFactory();
        Session session = factory.openSession();

        Transaction transaction = session.beginTransaction();

        try {

            int result = session.createMutationQuery(
                    "UPDATE Student SET city = :newCity WHERE name = :studentName")
                    .setParameter("newCity", "Bangalore")
                    .setParameter("studentName", "Rahul")
                    .executeUpdate();

            transaction.commit();

            System.out.println(result + " student record updated!");

        } catch (Exception e) {

            transaction.rollback();
            e.printStackTrace();

        } finally {

            session.close();
            factory.close();
        }
    }
}

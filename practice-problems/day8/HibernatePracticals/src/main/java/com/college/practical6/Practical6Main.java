
package com.college.practical6;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

public class Practical6Main {

    public static void main(String[] args) {

        // Create EntityManagerFactory
        EntityManagerFactory emf =
                Persistence.createEntityManagerFactory("studentPU");

        // Create EntityManager
        EntityManager em = emf.createEntityManager();

        // Create transaction
        EntityTransaction transaction = em.getTransaction();

        try {

            transaction.begin();

            // Create Student object
            Student student = new Student("Riya", 21, "Mumbai");

            // Insert student
            em.persist(student);

            transaction.commit();

            System.out.println("Student inserted successfully!");
            System.out.println("Generated ID: " + student.getId());

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            e.printStackTrace();

        } finally {

            em.close();
            emf.close();
        }
    }
}

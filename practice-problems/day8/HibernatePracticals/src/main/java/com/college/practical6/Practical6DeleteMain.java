
package com.college.practical6;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

public class Practical6DeleteMain {

    public static void main(String[] args) {

        EntityManagerFactory emf =
                Persistence.createEntityManagerFactory("studentPU");

        EntityManager em = emf.createEntityManager();

        EntityTransaction transaction = em.getTransaction();

        try {

            transaction.begin();

            // Find student with ID 1
            Student student = em.find(Student.class, 1);

            if (student != null) {

                // Delete student
                em.remove(student);

                System.out.println("Student deleted successfully!");

            } else {
                System.out.println("Student not found!");
            }

            transaction.commit();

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


package com.college.practical6;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class Practical6ReadMain {

    public static void main(String[] args) {

        // Create EntityManagerFactory
        EntityManagerFactory emf =
                Persistence.createEntityManagerFactory("studentPU");

        // Create EntityManager
        EntityManager em = emf.createEntityManager();

        try {

            // Retrieve student with ID 1
            Student student = em.find(Student.class, 1);

            if (student != null) {

                System.out.println("Student Found!");
                System.out.println("ID: " + student.getId());
                System.out.println("Name: " + student.getName());
                System.out.println("Age: " + student.getAge());
                System.out.println("City: " + student.getCity());

            } else {
                System.out.println("Student not found!");
            }

        } finally {

            em.close();
            emf.close();
        }
    }
}

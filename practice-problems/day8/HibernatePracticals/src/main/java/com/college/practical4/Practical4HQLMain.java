package com.college.practical4;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import java.util.List;

public class Practical4HQLMain {

    public static void main(String[] args) {

        Configuration cfg = new Configuration();
        cfg.configure("hibernate-practical4.cfg.xml");

        SessionFactory factory = cfg.buildSessionFactory();
        Session session = factory.openSession();

        // Retrieve students from Mumbai
        List<Student> students = session.createQuery(
                "FROM Student WHERE city = :city",
                Student.class)
                .setParameter("city", "Mumbai")
                .list();

        for (Student student : students) {
            System.out.println(student.getName() + " - " + student.getCity());
        }
        
        session.close();
        factory.close();
    }
}
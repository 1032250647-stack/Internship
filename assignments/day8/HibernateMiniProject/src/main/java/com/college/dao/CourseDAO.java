package com.college.dao;

import com.college.model.Course;
import com.college.util.HibernateUtil;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class CourseDAO {

    // Save a new course
    public void saveCourse(Course course) {

        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            transaction = session.beginTransaction();

            session.persist(course);

            transaction.commit();

            System.out.println("Course saved successfully!");

        } catch (Exception e) {

            if (transaction != null) {
                transaction.rollback();
            }

            e.printStackTrace();
        }
    }

    // Get all courses
    public List<Course> getAllCourses() {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                    "FROM Course", Course.class
            ).list();
        }
    }

    // HQL Query 1: Find courses with available seats
    public List<Course> getAvailableCourses() {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                    "FROM Course c WHERE c.availableSeats > 0",
                    Course.class
            ).list();
        }
    }

    // HQL Query 2: Find courses registered by a particular student
    public List<Course> getCoursesByStudent(int studentId) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                    "SELECT DISTINCT r.course FROM Registration r WHERE r.student.id = :studentId",
                    Course.class
            )
            .setParameter("studentId", studentId)
            .list();
        }
    }
}
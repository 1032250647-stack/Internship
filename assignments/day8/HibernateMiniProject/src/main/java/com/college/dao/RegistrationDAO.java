package com.college.dao;
import com.college.notification.NotificationClient;
import com.college.model.Student;
import com.college.model.Course;
import com.college.model.Registration;
import com.college.util.HibernateUtil;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDate;

public class RegistrationDAO {

    public boolean registerStudent(int studentId, int courseId) {

        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            transaction = session.beginTransaction();

            // Find student
            Student student = session.get(Student.class, studentId);

            // Find course
            Course course = session.get(Course.class, courseId);

            // Check whether student exists
            if (student == null) {
                System.out.println("Student not found!");
                transaction.rollback();
                return false;
            }

            // Check whether course exists
            if (course == null) {
                System.out.println("Course not found!");
                transaction.rollback();
                return false;
            }
            // Check duplicate registration
Long existingRegistration = session.createQuery(
        "SELECT COUNT(r) FROM Registration r " +
        "WHERE r.student.id = :studentId " +
        "AND r.course.id = :courseId",
        Long.class
)
.setParameter("studentId", studentId)
.setParameter("courseId", courseId)
.uniqueResult();

if (existingRegistration != null && existingRegistration > 0) {
    System.out.println("Student is already registered for this course!");
    transaction.rollback();
    return false;
}
            // Check available seats
            if (course.getAvailableSeats() <= 0) {
                System.out.println("No seats available!");
                transaction.rollback();
                return false;
            }

            // Create registration
            Registration registration = new Registration(
                    student,
                    course,
                    LocalDate.now()
            );

            // Save registration
            session.persist(registration);

            // Decrease available seats
            course.setAvailableSeats(course.getAvailableSeats() - 1);

            transaction.commit();

System.out.println("Student registered successfully!");
System.out.println("Remaining seats: " + course.getAvailableSeats());

// Send TCP notification after successful registration
String message = student.getName()
        + " registered for "
        + course.getName();

NotificationClient.sendNotification(message);

return true;    

        } catch (Exception e) {

            if (transaction != null) {
                transaction.rollback();
            }

            e.printStackTrace();
            return false;
        }
    }
}
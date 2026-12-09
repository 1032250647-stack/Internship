package com.college;

import com.college.entity.Student;
import com.college.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StudentRunner implements CommandLineRunner {

    private final StudentRepository studentRepository;

    public StudentRunner(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public void run(String... args) {

        // READ all students
        System.out.println("\nAll Students:");
        studentRepository.findAll().forEach(System.out::println);

        // UPDATE student
        Student student = studentRepository.findById(1).orElse(null);

        if (student != null) {
            student.setCity("Pune");
            studentRepository.save(student);

            System.out.println("\nStudent updated successfully!");
            System.out.println(student);
        } else {
            System.out.println("Student not found!");
        }

        // DELETE student
        studentRepository.deleteById(1);

        System.out.println("\nStudent deleted successfully!");

        // READ after deletion
        System.out.println("\nStudents after deletion:");
        studentRepository.findAll().forEach(System.out::println);
    }
}
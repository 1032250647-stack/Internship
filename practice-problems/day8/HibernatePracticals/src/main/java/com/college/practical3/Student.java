package com.college.practical3;

import jakarta.persistence.*;
import java.util.List;
import java.util.ArrayList;

@Entity(name = "P3Student")
@Table(name = "p3_students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int studentId;

    private String name;

    private int age;

    @OneToMany(mappedBy = "student",
               cascade = CascadeType.ALL)
    private List<Registration> registrations = new ArrayList<>();

    public Student() {
    }

    public Student(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public List<Registration> getRegistrations() {
        return registrations;
    }

    public void addRegistration(Registration registration) {
        registrations.add(registration);
        registration.setStudent(this);
    }
}
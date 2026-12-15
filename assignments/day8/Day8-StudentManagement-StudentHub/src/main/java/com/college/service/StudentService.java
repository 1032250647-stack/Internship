package com.college.service;

import com.college.dto.*;
import com.college.entity.*;
import com.college.exception.NotFoundException;
import com.college.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentService {

    private final StudentRepository students;
    private final DepartmentRepository departments;
    private final CourseRepository courses;

    public StudentService(StudentRepository s, DepartmentRepository d, CourseRepository c) {
        this.students = s;
        this.departments = d;
        this.courses = c;
    }

    private StudentResponse dto(Student s) {
        return new StudentResponse(
                s.getId(),
                s.getName(),
                s.getCgpa(),
                s.getDepartment().getId(),
                s.getDepartment().getName(),
                s.getCourses().stream().map(Course::getTitle).collect(Collectors.toSet())
        );
    }

    @Transactional(readOnly = true)
    public Page<StudentResponse> search(String q, Long dept, int page, int size, String sort, String dir) {
        String field = Set.of("id", "name", "cgpa").contains(sort) ? sort : "id";
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return students.search(
                q == null ? "" : q,
                dept,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(direction, field))
        ).map(this::dto);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> details() {
        return students.findAllWithDetails().stream().map(this::dto).toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse get(Long id) {
        return dto(students.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found: " + id)));
    }

    public StudentResponse save(StudentRequest r, Long id) {
        Student s = id == null
                ? new Student()
                : students.findById(id).orElseThrow(() -> new NotFoundException("Student not found: " + id));
        s.setName(r.name());
        s.setCgpa(r.cgpa());
        s.setDepartment(departments.findById(r.departmentId())
                .orElseThrow(() -> new NotFoundException("Department not found: " + r.departmentId())));
        return dto(students.save(s));
    }

    public void delete(Long id) {
        if (!students.existsById(id)) {
            throw new NotFoundException("Student not found: " + id);
        }
        students.deleteById(id);
    }

    public void enroll(Long sid, Long cid) {
        Student s = students.findById(sid)
                .orElseThrow(() -> new NotFoundException("Student not found: " + sid));
        Course c = courses.findById(cid)
                .orElseThrow(() -> new NotFoundException("Course not found: " + cid));
        s.getCourses().add(c);
        students.save(s);
    }

    public void unenroll(Long sid, Long cid) {
        Student s = students.findById(sid)
                .orElseThrow(() -> new NotFoundException("Student not found: " + sid));
        s.getCourses().removeIf(c -> c.getId().equals(cid));
        students.save(s);
    }
}

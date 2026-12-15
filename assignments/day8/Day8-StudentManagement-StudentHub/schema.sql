CREATE DATABASE IF NOT EXISTS day8_student_management;
USE day8_student_management;
-- Hibernate creates/updates departments, students, courses and enrollments.
INSERT INTO departments(name) SELECT 'Computer Science' WHERE NOT EXISTS (SELECT 1 FROM departments WHERE name='Computer Science');
INSERT INTO departments(name) SELECT 'Information Technology' WHERE NOT EXISTS (SELECT 1 FROM departments WHERE name='Information Technology');
INSERT INTO courses(title) SELECT 'Advanced Java' WHERE NOT EXISTS (SELECT 1 FROM courses WHERE title='Advanced Java');
INSERT INTO courses(title) SELECT 'Database Systems' WHERE NOT EXISTS (SELECT 1 FROM courses WHERE title='Database Systems');

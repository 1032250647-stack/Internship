package com.college.servlet;

import com.college.dao.CourseDAO;
import com.college.model.Course;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/courses")
public class CourseServlet extends HttpServlet {

    private CourseDAO courseDAO;

    @Override
    public void init() {
        courseDAO = new CourseDAO();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        List<Course> courses = courseDAO.getAvailableCourses();

        request.setAttribute("courses", courses);

        request.getRequestDispatcher(
                "/WEB-INF/views/courses.jsp"
        ).forward(request, response);
    }
}
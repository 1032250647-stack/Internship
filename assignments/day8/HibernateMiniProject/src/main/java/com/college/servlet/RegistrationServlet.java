
package com.college.servlet;

import com.college.dao.RegistrationDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/register")
public class RegistrationServlet extends HttpServlet {

    private RegistrationDAO registrationDAO;

    @Override
    public void init() {
        registrationDAO = new RegistrationDAO();
    }

    // Display registration form
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String courseId = request.getParameter("courseId");

        request.setAttribute("courseId", courseId);

        request.getRequestDispatcher(
                "/WEB-INF/views/registration.jsp"
        ).forward(request, response);
    }

    // Process registration
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {
            int studentId = Integer.parseInt(
                    request.getParameter("studentId")
            );

            int courseId = Integer.parseInt(
                    request.getParameter("courseId")
            );

            boolean success = registrationDAO.registerStudent(
                    studentId, courseId
            );

            if (success) {
                request.setAttribute(
                        "message",
                        "Registration successful!"
                );
            } else {
                request.setAttribute(
                        "message",
                        "Registration failed. You may already be registered, or the course may have no seats."
                );
            }

        } catch (NumberFormatException e) {

            request.setAttribute(
                    "message",
                    "Please enter valid student and course IDs."
            );
        }

        request.getRequestDispatcher(
                "/WEB-INF/views/registration-result.jsp"
        ).forward(request, response);
    }
}

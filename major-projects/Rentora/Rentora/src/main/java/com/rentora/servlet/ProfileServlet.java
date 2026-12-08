package com.rentora.servlet;

import com.rentora.dao.UserDAO;
import com.rentora.model.User;
import com.rentora.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/auth/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = (User) request.getSession(false).getAttribute("currentUser");
        String fullName = ValidationUtil.trimOrNull(request.getParameter("fullName"));
        String phone = ValidationUtil.trimOrNull(request.getParameter("phone"));

        if (ValidationUtil.isBlank(fullName) || fullName.length() < 2) {
            request.setAttribute("error", "Full name must be at least 2 characters.");
            request.getRequestDispatcher("/WEB-INF/views/auth/profile.jsp").forward(request, response);
            return;
        }
        if (!ValidationUtil.isBlank(phone) && !ValidationUtil.isValidPhone(phone)) {
            request.setAttribute("error", "Please enter a valid phone number.");
            request.getRequestDispatcher("/WEB-INF/views/auth/profile.jsp").forward(request, response);
            return;
        }

        if (userDAO.updateProfile(currentUser.getUserId(), fullName, phone)) {
            User updated = userDAO.getUserById(currentUser.getUserId());
            request.getSession(false).setAttribute("currentUser", updated);
            request.setAttribute("success", "Profile updated successfully.");
        } else {
            request.setAttribute("error", "Could not update profile.");
        }
        request.getRequestDispatcher("/WEB-INF/views/auth/profile.jsp").forward(request, response);
    }
}

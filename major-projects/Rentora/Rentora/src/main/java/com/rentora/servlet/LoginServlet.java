package com.rentora.servlet;

import com.rentora.dao.UserDAO;
import com.rentora.model.User;
import com.rentora.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("currentUser") instanceof User user) {
            redirectByRole(request, response, user);
            return;
        }
        request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = ValidationUtil.trimOrNull(request.getParameter("email"));
        String password = request.getParameter("password");

        if (ValidationUtil.isBlank(email) || ValidationUtil.isBlank(password)) {
            request.setAttribute("error", "Email and password are required.");
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
            return;
        }

        User user = userDAO.authenticateCredentials(email, password);
        if (user == null) {
            request.setAttribute("error", "Invalid email or password.");
            request.setAttribute("emailValue", email);
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
            return;
        }

        if ("BLOCKED".equals(user.getAccountStatus())) {
            request.setAttribute("error", "Your account has been blocked. Please contact an administrator.");
            request.setAttribute("emailValue", email);
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
            return;
        }

        // Regenerate session ID to prevent session fixation
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute("currentUser", user);
        ValidationUtil.ensureCsrfToken(session);

        redirectByRole(request, response, user);
    }

    private void redirectByRole(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        String ctx = request.getContextPath();
        if ("ADMIN".equals(user.getRole())) {
            response.sendRedirect(ctx + "/admin/dashboard");
        } else if ("OWNER".equals(user.getRole())) {
            if ("PENDING".equals(user.getAccountStatus())) {
                response.sendRedirect(ctx + "/owner/pending");
            } else {
                response.sendRedirect(ctx + "/owner/dashboard");
            }
        } else {
            response.sendRedirect(ctx + "/customer/dashboard");
        }
    }
}

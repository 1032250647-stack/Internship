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
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(urlPatterns = {"/admin/users", "/admin/owner/approve", "/admin/owner/reject", "/admin/user/status"})
public class AdminUserServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("pendingOwners", userDAO.getPendingOwners());
        request.setAttribute("users", userDAO.getAllUsers());
        request.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User admin = (User) request.getSession(false).getAttribute("currentUser");
        Integer userId = ValidationUtil.parsePositiveInt(request.getParameter("userId"));
        String path = request.getServletPath();
        String ctx = request.getContextPath();

        if (userId == null) {
            response.sendRedirect(ctx + "/admin/users?error=" + encode("Invalid user ID."));
            return;
        }

        boolean ok = false;
        String msg = "User updated.";
        if ("/admin/owner/approve".equals(path)) {
            ok = userDAO.approveOwner(userId);
            msg = "Owner approved and activated.";
        } else if ("/admin/owner/reject".equals(path)) {
            ok = userDAO.rejectOwner(userId);
            msg = "Pending owner rejected/blocked.";
        } else if ("/admin/user/status".equals(path)) {
            String status = ValidationUtil.trimOrNull(request.getParameter("accountStatus"));
            ok = userDAO.updateAccountStatus(userId, status, admin.getUserId());
            msg = "Account status updated to " + status + ".";
        }

        if (ok) {
            response.sendRedirect(ctx + "/admin/users?success=" + encode(msg));
        } else {
            response.sendRedirect(ctx + "/admin/users?error=" + encode("Operation not allowed or failed."));
        }
    }

    private String encode(String msg) {
        return URLEncoder.encode(msg == null ? "Action failed" : msg, StandardCharsets.UTF_8);
    }
}

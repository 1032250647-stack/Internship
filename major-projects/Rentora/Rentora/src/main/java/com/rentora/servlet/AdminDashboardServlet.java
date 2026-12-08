package com.rentora.servlet;

import com.rentora.dao.DisputeDAO;
import com.rentora.dao.EquipmentDAO;
import com.rentora.dao.UserDAO;
import com.rentora.service.AdminService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final AdminService adminService = new AdminService();
    private final UserDAO userDAO = new UserDAO();
    private final EquipmentDAO equipmentDAO = new EquipmentDAO();
    private final DisputeDAO disputeDAO = new DisputeDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("stats", adminService.getDashboardStats());
        request.setAttribute("pendingOwners", userDAO.getPendingOwners());
        request.setAttribute("pendingEquipment", equipmentDAO.getPendingEquipmentViews());
        request.setAttribute("allDisputes", disputeDAO.getAllDisputes());
        request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
    }
}

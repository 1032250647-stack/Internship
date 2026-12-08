package com.rentora.servlet;

import com.rentora.dao.EquipmentDAO;
import com.rentora.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(urlPatterns = {"/admin/equipment", "/admin/equipment/approve", "/admin/equipment/reject"})
public class AdminEquipmentServlet extends HttpServlet {

    private final EquipmentDAO equipmentDAO = new EquipmentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("pendingEquipment", equipmentDAO.getPendingEquipmentViews());
        request.setAttribute("allEquipment", equipmentDAO.getAllEquipmentViews());
        request.getRequestDispatcher("/WEB-INF/views/admin/equipment.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer equipmentId = ValidationUtil.parsePositiveInt(request.getParameter("equipmentId"));
        String path = request.getServletPath();
        String ctx = request.getContextPath();

        if (equipmentId == null) {
            response.sendRedirect(ctx + "/admin/equipment?error=" + encode("Invalid equipment ID."));
            return;
        }

        String status = "/admin/equipment/approve".equals(path) ? "APPROVED" : "REJECTED";
        if (equipmentDAO.updateApprovalStatus(equipmentId, status)) {
            response.sendRedirect(ctx + "/admin/equipment?success=" + encode("Equipment #" + equipmentId + " marked " + status + "."));
        } else {
            response.sendRedirect(ctx + "/admin/equipment?error=" + encode("Could not update equipment approval."));
        }
    }

    private String encode(String msg) {
        return URLEncoder.encode(msg == null ? "Action failed" : msg, StandardCharsets.UTF_8);
    }
}

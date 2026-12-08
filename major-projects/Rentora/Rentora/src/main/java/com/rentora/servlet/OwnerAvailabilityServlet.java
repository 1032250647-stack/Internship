package com.rentora.servlet;

import com.rentora.dao.EquipmentAvailabilityDAO;
import com.rentora.dao.EquipmentDAO;
import com.rentora.model.Equipment;
import com.rentora.model.EquipmentAvailability;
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
import java.sql.Timestamp;

@WebServlet("/owner/equipment/availability")
public class OwnerAvailabilityServlet extends HttpServlet {

    private final EquipmentDAO equipmentDAO = new EquipmentDAO();
    private final EquipmentAvailabilityDAO availabilityDAO = new EquipmentAvailabilityDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User owner = (User) request.getSession(false).getAttribute("currentUser");
        Integer equipmentId = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        Equipment eq = equipmentId == null ? null : equipmentDAO.getEquipmentById(equipmentId);

        if (eq == null || eq.getOwnerId() != owner.getUserId()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
            return;
        }

        request.setAttribute("equipment", eq);
        request.setAttribute("periods", availabilityDAO.getAvailabilityByEquipment(equipmentId));
        request.getRequestDispatcher("/WEB-INF/views/owner/availability.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User owner = (User) request.getSession(false).getAttribute("currentUser");
        Integer equipmentId = ValidationUtil.parsePositiveInt(request.getParameter("equipmentId"));
        Equipment eq = equipmentId == null ? null : equipmentDAO.getEquipmentById(equipmentId);

        if (eq == null || eq.getOwnerId() != owner.getUserId()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
            return;
        }

        String ctx = request.getContextPath();
        String action = ValidationUtil.trimOrNull(request.getParameter("action"));

        if ("delete".equals(action)) {
            Integer availabilityId = ValidationUtil.parsePositiveInt(request.getParameter("availabilityId"));
            if (availabilityId != null && availabilityDAO.deleteAvailability(availabilityId, equipmentId)) {
                response.sendRedirect(ctx + "/owner/equipment/availability?id=" + equipmentId + "&success=" + encode("Availability period removed."));
            } else {
                response.sendRedirect(ctx + "/owner/equipment/availability?id=" + equipmentId + "&error=" + encode("Could not remove availability period."));
            }
            return;
        }

        Timestamp start = ValidationUtil.parseDateTimeLocal(request.getParameter("startDatetime"));
        Timestamp end = ValidationUtil.parseDateTimeLocal(request.getParameter("endDatetime"));
        String status = ValidationUtil.trimOrNull(request.getParameter("availabilityStatus"));
        String reason = ValidationUtil.trimOrNull(request.getParameter("reason"));

        if (start == null || end == null || !end.after(start)) {
            response.sendRedirect(ctx + "/owner/equipment/availability?id=" + equipmentId + "&error=" + encode("End date/time must be after start date/time."));
            return;
        }

        EquipmentAvailability period = new EquipmentAvailability();
        period.setEquipmentId(equipmentId);
        period.setStartDatetime(start);
        period.setEndDatetime(end);
        period.setAvailabilityStatus(status);
        period.setReason(reason);

        if (availabilityDAO.addAvailability(period) > 0) {
            response.sendRedirect(ctx + "/owner/equipment/availability?id=" + equipmentId + "&success=" + encode("Availability calendar updated."));
        } else {
            response.sendRedirect(ctx + "/owner/equipment/availability?id=" + equipmentId + "&error=" + encode("Invalid availability period or status."));
        }
    }

    private String encode(String msg) {
        return URLEncoder.encode(msg == null ? "Action failed" : msg, StandardCharsets.UTF_8);
    }
}

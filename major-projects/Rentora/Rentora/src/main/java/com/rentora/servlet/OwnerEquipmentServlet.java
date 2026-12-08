package com.rentora.servlet;

import com.rentora.dao.CategoryDAO;
import com.rentora.dao.EquipmentDAO;
import com.rentora.model.Equipment;
import com.rentora.model.User;
import com.rentora.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(urlPatterns = {
        "/owner/equipment",
        "/owner/equipment/add",
        "/owner/equipment/edit",
        "/owner/equipment/delete",
        "/owner/equipment/status"
})
public class OwnerEquipmentServlet extends HttpServlet {

    private final EquipmentDAO equipmentDAO = new EquipmentDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User owner = (User) request.getSession(false).getAttribute("currentUser");
        String path = request.getServletPath();

        if ("/owner/equipment".equals(path)) {
            request.setAttribute("equipmentList", equipmentDAO.getEquipmentViewsByOwner(owner.getUserId()));
            request.getRequestDispatcher("/WEB-INF/views/owner/equipment-list.jsp").forward(request, response);
            return;
        }

        request.setAttribute("categories", categoryDAO.getAllActiveCategories());
        if ("/owner/equipment/add".equals(path)) {
            request.setAttribute("mode", "add");
            request.getRequestDispatcher("/WEB-INF/views/owner/equipment-form.jsp").forward(request, response);
            return;
        }

        if ("/owner/equipment/edit".equals(path)) {
            Integer id = ValidationUtil.parsePositiveInt(request.getParameter("id"));
            Equipment eq = id == null ? null : equipmentDAO.getEquipmentById(id);
            if (eq == null || eq.getOwnerId() != owner.getUserId()) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
                return;
            }
            request.setAttribute("mode", "edit");
            request.setAttribute("equipment", eq);
            request.getRequestDispatcher("/WEB-INF/views/owner/equipment-form.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User owner = (User) request.getSession(false).getAttribute("currentUser");
        String path = request.getServletPath();
        String ctx = request.getContextPath();

        if ("/owner/equipment/delete".equals(path)) {
            Integer id = ValidationUtil.parsePositiveInt(request.getParameter("equipmentId"));
            if (id != null && equipmentDAO.deleteEquipment(id, owner.getUserId())) {
                response.sendRedirect(ctx + "/owner/equipment?success=" + encode("Equipment deleted."));
            } else {
                response.sendRedirect(ctx + "/owner/equipment?error=" + encode("Could not delete equipment (it may have active requests/bookings)."));
            }
            return;
        }

        if ("/owner/equipment/status".equals(path)) {
            Integer id = ValidationUtil.parsePositiveInt(request.getParameter("equipmentId"));
            String status = ValidationUtil.trimOrNull(request.getParameter("availabilityStatus"));
            if (id != null && equipmentDAO.updateAvailability(id, owner.getUserId(), status)) {
                response.sendRedirect(ctx + "/owner/equipment?success=" + encode("Availability status updated to " + status + "."));
            } else {
                response.sendRedirect(ctx + "/owner/equipment?error=" + encode("Could not update availability status."));
            }
            return;
        }

        // Add or Edit equipment
        boolean isEdit = "/owner/equipment/edit".equals(path);
        Integer equipmentId = isEdit ? ValidationUtil.parsePositiveInt(request.getParameter("equipmentId")) : null;

        if (isEdit) {
            Equipment existing = equipmentId == null ? null : equipmentDAO.getEquipmentById(equipmentId);
            if (existing == null || existing.getOwnerId() != owner.getUserId()) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
                return;
            }
        }

        Integer categoryId = ValidationUtil.parsePositiveInt(request.getParameter("categoryId"));
        String name = ValidationUtil.trimOrNull(request.getParameter("equipmentName"));
        String brand = ValidationUtil.trimOrNull(request.getParameter("brand"));
        String model = ValidationUtil.trimOrNull(request.getParameter("model"));
        String description = ValidationUtil.trimOrNull(request.getParameter("description"));
        String condition = ValidationUtil.trimOrNull(request.getParameter("conditionStatus"));
        BigDecimal price = ValidationUtil.parsePositiveDecimal(request.getParameter("rentalPrice"));
        String priceUnit = ValidationUtil.trimOrNull(request.getParameter("priceUnit"));
        BigDecimal deposit = ValidationUtil.parseNonNegativeDecimal(request.getParameter("securityDeposit"));

        Equipment eq = new Equipment();
        if (equipmentId != null) eq.setEquipmentId(equipmentId);
        eq.setOwnerId(owner.getUserId());
        if (categoryId != null) eq.setCategoryId(categoryId);
        eq.setEquipmentName(name);
        eq.setBrand(brand);
        eq.setModel(model);
        eq.setDescription(description);
        eq.setConditionStatus(condition);
        eq.setRentalPrice(price);
        eq.setPriceUnit(priceUnit);
        eq.setSecurityDeposit(deposit == null ? BigDecimal.ZERO : deposit);

        String validationError = validateEquipment(categoryId, name, condition, price, priceUnit, deposit);
        if (validationError != null) {
            request.setAttribute("error", validationError);
            request.setAttribute("mode", isEdit ? "edit" : "add");
            request.setAttribute("equipment", eq);
            request.setAttribute("categories", categoryDAO.getAllActiveCategories());
            request.getRequestDispatcher("/WEB-INF/views/owner/equipment-form.jsp").forward(request, response);
            return;
        }

        if (isEdit) {
            if (equipmentDAO.updateEquipment(eq)) {
                response.sendRedirect(ctx + "/owner/equipment?success=" + encode("Equipment updated and submitted for admin approval."));
            } else {
                request.setAttribute("error", "Failed to update equipment.");
                request.setAttribute("mode", "edit");
                request.setAttribute("equipment", eq);
                request.setAttribute("categories", categoryDAO.getAllActiveCategories());
                request.getRequestDispatcher("/WEB-INF/views/owner/equipment-form.jsp").forward(request, response);
            }
        } else {
            if (equipmentDAO.addEquipment(eq)) {
                response.sendRedirect(ctx + "/owner/equipment/images?id=" + eq.getEquipmentId() + "&success=" + encode("Equipment added (pending admin approval). Now upload photos."));
            } else {
                request.setAttribute("error", "Failed to create equipment listing.");
                request.setAttribute("mode", "add");
                request.setAttribute("equipment", eq);
                request.setAttribute("categories", categoryDAO.getAllActiveCategories());
                request.getRequestDispatcher("/WEB-INF/views/owner/equipment-form.jsp").forward(request, response);
            }
        }
    }

    private String validateEquipment(Integer categoryId, String name, String condition,
                                     BigDecimal price, String priceUnit, BigDecimal deposit) {
        if (categoryId == null || categoryDAO.getCategoryById(categoryId) == null) {
            return "Please select a valid category.";
        }
        if (ValidationUtil.isBlank(name) || name.length() < 3) {
            return "Equipment name must be at least 3 characters.";
        }
        if (!"NEW".equals(condition) && !"LIKE_NEW".equals(condition)
                && !"GOOD".equals(condition) && !"FAIR".equals(condition)) {
            return "Invalid condition status.";
        }
        if (price == null) {
            return "Rental price must be greater than 0.";
        }
        if (!"HOUR".equals(priceUnit) && !"DAY".equals(priceUnit) && !"WEEK".equals(priceUnit)) {
            return "Invalid price unit.";
        }
        if (deposit == null) {
            return "Security deposit must be 0 or greater.";
        }
        return null;
    }

    private String encode(String msg) {
        return URLEncoder.encode(msg == null ? "Action failed" : msg, StandardCharsets.UTF_8);
    }
}

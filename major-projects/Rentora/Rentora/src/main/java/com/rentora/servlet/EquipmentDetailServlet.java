package com.rentora.servlet;

import com.rentora.dao.EquipmentAvailabilityDAO;
import com.rentora.dao.EquipmentDAO;
import com.rentora.dao.EquipmentImageDAO;
import com.rentora.dao.ReviewDAO;
import com.rentora.model.Equipment;
import com.rentora.model.EquipmentAvailability;
import com.rentora.model.EquipmentImage;
import com.rentora.model.EquipmentView;
import com.rentora.model.Review;
import com.rentora.model.User;
import com.rentora.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/equipment/detail")
public class EquipmentDetailServlet extends HttpServlet {

    private final EquipmentDAO equipmentDAO = new EquipmentDAO();
    private final EquipmentImageDAO imageDAO = new EquipmentImageDAO();
    private final EquipmentAvailabilityDAO availabilityDAO = new EquipmentAvailabilityDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer equipmentId = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        if (equipmentId == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        EquipmentView view = equipmentDAO.getEquipmentViewById(equipmentId);
        if (view == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Equipment eq = view.getEquipment();
        HttpSession session = request.getSession(false);
        User currentUser = session == null ? null : (User) session.getAttribute("currentUser");
        boolean isAdmin = currentUser != null && "ADMIN".equals(currentUser.getRole());
        boolean isOwner = currentUser != null && currentUser.getUserId() == eq.getOwnerId();

        if (!"APPROVED".equals(eq.getApprovalStatus()) && !isAdmin && !isOwner) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        List<EquipmentImage> images = imageDAO.getImagesByEquipment(equipmentId);
        List<EquipmentAvailability> availabilityPeriods = availabilityDAO.getAvailabilityByEquipment(equipmentId);
        List<Review> reviews = reviewDAO.getReviewsByEquipment(equipmentId);

        request.setAttribute("item", view);
        request.setAttribute("images", images);
        request.setAttribute("availabilityPeriods", availabilityPeriods);
        request.setAttribute("reviews", reviews);

        request.getRequestDispatcher("/WEB-INF/views/equipment/detail.jsp").forward(request, response);
    }
}

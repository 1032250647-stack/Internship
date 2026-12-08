package com.rentora.servlet;

import com.rentora.dao.RentalRequestDAO;
import com.rentora.model.User;
import com.rentora.service.RentalService;
import com.rentora.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(urlPatterns = {"/owner/requests", "/owner/request/approve", "/owner/request/reject"})
public class OwnerRequestServlet extends HttpServlet {

    private final RentalRequestDAO requestDAO = new RentalRequestDAO();
    private final RentalService rentalService = new RentalService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User owner = (User) request.getSession(false).getAttribute("currentUser");
        request.setAttribute("requests", requestDAO.getRequestViewsByOwner(owner.getUserId()));
        request.getRequestDispatcher("/WEB-INF/views/owner/requests.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User owner = (User) request.getSession(false).getAttribute("currentUser");
        Integer requestId = ValidationUtil.parsePositiveInt(request.getParameter("requestId"));
        String path = request.getServletPath();
        String ctx = request.getContextPath();

        if (requestId == null) {
            response.sendRedirect(ctx + "/owner/requests?error=" + encode("Invalid request ID."));
            return;
        }

        try {
            if ("/owner/request/approve".equals(path)) {
                int bookingId = rentalService.approveRequestAndCreateBooking(requestId, owner.getUserId());
                response.sendRedirect(ctx + "/owner/booking/detail?id=" + bookingId + "&success=" + encode("Request approved and Booking #" + bookingId + " created."));
            } else if ("/owner/request/reject".equals(path)) {
                if (requestDAO.updateRequestStatus(requestId, owner.getUserId(), "REJECTED")) {
                    response.sendRedirect(ctx + "/owner/requests?success=" + encode("Request rejected."));
                } else {
                    response.sendRedirect(ctx + "/owner/requests?error=" + encode("Could not reject request (it may not be PENDING or not yours)."));
                }
            }
        } catch (Exception e) {
            response.sendRedirect(ctx + "/owner/requests?error=" + encode(e.getMessage()));
        }
    }

    private String encode(String msg) {
        return URLEncoder.encode(msg == null ? "Action failed" : msg, StandardCharsets.UTF_8);
    }
}

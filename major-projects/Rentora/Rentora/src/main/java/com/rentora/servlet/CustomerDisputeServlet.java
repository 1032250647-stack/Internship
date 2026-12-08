package com.rentora.servlet;

import com.rentora.dao.BookingDAO;
import com.rentora.dao.DisputeDAO;
import com.rentora.model.User;
import com.rentora.service.RentalService;
import com.rentora.util.UploadUtil;
import com.rentora.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(urlPatterns = {"/customer/disputes", "/customer/dispute/create"})
@MultipartConfig(maxFileSize = UploadUtil.MAX_IMAGE_BYTES, maxRequestSize = UploadUtil.MAX_IMAGE_BYTES + 1024 * 1024)
public class CustomerDisputeServlet extends HttpServlet {

    private final DisputeDAO disputeDAO = new DisputeDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final RentalService rentalService = new RentalService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User customer = (User) request.getSession(false).getAttribute("currentUser");
        request.setAttribute("disputes", disputeDAO.getDisputesByUser(customer.getUserId()));
        request.setAttribute("bookings", bookingDAO.getBookingViewsByCustomer(customer.getUserId()));
        request.getRequestDispatcher("/WEB-INF/views/customer/disputes.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!ValidationUtil.isValidCsrfToken(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid security token.");
            return;
        }
        User customer = (User) request.getSession(false).getAttribute("currentUser");
        Integer bookingId = ValidationUtil.parsePositiveInt(request.getParameter("bookingId"));
        String disputeType = ValidationUtil.trimOrNull(request.getParameter("disputeType"));
        String description = ValidationUtil.trimOrNull(request.getParameter("description"));
        String ctx = request.getContextPath();

        if (bookingId == null) {
            response.sendRedirect(ctx + "/customer/disputes?error=" + encode("Please select a valid booking."));
            return;
        }

        try {
            String evidencePath = null;
            Part photoPart = request.getPart("evidencePhoto");
            if (photoPart != null && photoPart.getSize() > 0) {
                evidencePath = UploadUtil.saveValidatedImage(photoPart, "evidence");
            }
            rentalService.submitDispute(bookingId, customer.getUserId(), disputeType, description, evidencePath);
            response.sendRedirect(ctx + "/customer/disputes?success=" + encode("Dispute submitted and marked OPEN for admin review."));
        } catch (Exception e) {
            response.sendRedirect(ctx + "/customer/disputes?error=" + encode(e.getMessage()));
        }
    }

    private String encode(String msg) {
        return URLEncoder.encode(msg == null ? "Could not submit dispute" : msg, StandardCharsets.UTF_8);
    }
}

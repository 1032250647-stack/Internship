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
import java.sql.Timestamp;

@WebServlet(urlPatterns = {"/customer/requests", "/customer/request/create", "/customer/request/cancel"})
public class CustomerRequestServlet extends HttpServlet {

    private final RentalRequestDAO requestDAO = new RentalRequestDAO();
    private final RentalService rentalService = new RentalService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User customer = (User) request.getSession(false).getAttribute("currentUser");
        request.setAttribute("requests", requestDAO.getRequestViewsByCustomer(customer.getUserId()));
        request.getRequestDispatcher("/WEB-INF/views/customer/requests.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        User customer = (User) request.getSession(false).getAttribute("currentUser");
        String ctx = request.getContextPath();

        if ("/customer/request/create".equals(path)) {
            Integer equipmentId = ValidationUtil.parsePositiveInt(request.getParameter("equipmentId"));
            Timestamp start = ValidationUtil.parseDateTimeLocal(request.getParameter("startDatetime"));
            Timestamp end = ValidationUtil.parseDateTimeLocal(request.getParameter("endDatetime"));

            if (equipmentId == null) {
                response.sendRedirect(ctx + "/equipment?error=Invalid+equipment");
                return;
            }
            try {
                rentalService.submitRentalRequest(customer.getUserId(), equipmentId, start, end);
                response.sendRedirect(ctx + "/customer/requests?success=" + encode("Rental request submitted! Waiting for owner approval."));
            } catch (Exception e) {
                response.sendRedirect(ctx + "/equipment/detail?id=" + equipmentId + "&error=" + encode(e.getMessage()));
            }
            return;
        }

        if ("/customer/request/cancel".equals(path)) {
            Integer requestId = ValidationUtil.parsePositiveInt(request.getParameter("requestId"));
            if (requestId != null && requestDAO.cancelRequest(requestId, customer.getUserId())) {
                response.sendRedirect(ctx + "/customer/requests?success=" + encode("Request cancelled."));
            } else {
                response.sendRedirect(ctx + "/customer/requests?error=" + encode("Only your own PENDING requests can be cancelled."));
            }
        }
    }

    private String encode(String msg) {
        return URLEncoder.encode(msg == null ? "Action failed" : msg, StandardCharsets.UTF_8);
    }
}

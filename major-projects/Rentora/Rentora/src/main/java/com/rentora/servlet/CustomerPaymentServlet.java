package com.rentora.servlet;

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

@WebServlet("/customer/payment/simulate")
public class CustomerPaymentServlet extends HttpServlet {

    private final RentalService rentalService = new RentalService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User customer = (User) request.getSession(false).getAttribute("currentUser");
        Integer bookingId = ValidationUtil.parsePositiveInt(request.getParameter("bookingId"));
        String paymentType = ValidationUtil.trimOrNull(request.getParameter("paymentType"));
        String paymentMethod = ValidationUtil.trimOrNull(request.getParameter("paymentMethod"));
        String ctx = request.getContextPath();

        if (bookingId == null) {
            response.sendRedirect(ctx + "/customer/bookings?error=" + encode("Invalid booking ID."));
            return;
        }

        try {
            rentalService.recordSimulatedPayment(bookingId, customer.getUserId(), paymentType, paymentMethod);
            String msg = "CASH".equals(paymentMethod)
                    ? "Demo cash payment recorded as PENDING (awaiting owner/admin confirmation)."
                    : "Demo " + paymentType.toLowerCase() + " payment recorded successfully.";
            response.sendRedirect(ctx + "/customer/booking/detail?id=" + bookingId + "&success=" + encode(msg));
        } catch (Exception e) {
            response.sendRedirect(ctx + "/customer/booking/detail?id=" + bookingId + "&error=" + encode(e.getMessage()));
        }
    }

    private String encode(String msg) {
        return URLEncoder.encode(msg == null ? "Payment failed" : msg, StandardCharsets.UTF_8);
    }
}

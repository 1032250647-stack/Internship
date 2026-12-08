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

@WebServlet("/customer/review/create")
public class CustomerReviewServlet extends HttpServlet {

    private final RentalService rentalService = new RentalService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User customer = (User) request.getSession(false).getAttribute("currentUser");
        Integer bookingId = ValidationUtil.parsePositiveInt(request.getParameter("bookingId"));
        Integer rating = ValidationUtil.parsePositiveInt(request.getParameter("rating"));
        String comment = ValidationUtil.trimOrNull(request.getParameter("reviewComment"));
        String ctx = request.getContextPath();

        if (bookingId == null) {
            response.sendRedirect(ctx + "/customer/bookings?error=" + encode("Invalid booking."));
            return;
        }

        try {
            if (rating == null) {
                throw new IllegalArgumentException("Please choose a rating between 1 and 5.");
            }
            rentalService.submitReview(bookingId, customer.getUserId(), rating, comment);
            response.sendRedirect(ctx + "/customer/booking/detail?id=" + bookingId + "&success=" + encode("Thank you! Your review has been published."));
        } catch (Exception e) {
            response.sendRedirect(ctx + "/customer/booking/detail?id=" + bookingId + "&error=" + encode(e.getMessage()));
        }
    }

    private String encode(String msg) {
        return URLEncoder.encode(msg == null ? "Could not submit review" : msg, StandardCharsets.UTF_8);
    }
}

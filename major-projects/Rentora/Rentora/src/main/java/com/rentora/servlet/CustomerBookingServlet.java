package com.rentora.servlet;

import com.rentora.dao.BookingDAO;
import com.rentora.dao.DepositDAO;
import com.rentora.dao.DisputeDAO;
import com.rentora.dao.PaymentDAO;
import com.rentora.dao.ReturnRecordDAO;
import com.rentora.dao.ReviewDAO;
import com.rentora.model.BookingView;
import com.rentora.model.Payment;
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
import java.util.List;

@WebServlet(urlPatterns = {"/customer/bookings", "/customer/booking/detail", "/customer/booking/cancel"})
public class CustomerBookingServlet extends HttpServlet {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final DepositDAO depositDAO = new DepositDAO();
    private final ReturnRecordDAO returnRecordDAO = new ReturnRecordDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final DisputeDAO disputeDAO = new DisputeDAO();
    private final RentalService rentalService = new RentalService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User customer = (User) request.getSession(false).getAttribute("currentUser");
        String path = request.getServletPath();

        if ("/customer/bookings".equals(path)) {
            request.setAttribute("bookings", bookingDAO.getBookingViewsByCustomer(customer.getUserId()));
            request.getRequestDispatcher("/WEB-INF/views/customer/bookings.jsp").forward(request, response);
            return;
        }

        Integer bookingId = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        if (bookingId == null) {
            response.sendRedirect(request.getContextPath() + "/customer/bookings");
            return;
        }

        BookingView bv = bookingDAO.getBookingViewById(bookingId);
        if (bv == null || bv.getCustomerId() != customer.getUserId()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
            return;
        }

        List<Payment> payments = paymentDAO.getPaymentsByBooking(bookingId);
        boolean rentalPaid = payments.stream().anyMatch(p -> "RENTAL".equals(p.getPaymentType()) && "SUCCESS".equals(p.getPaymentStatus()));

        request.setAttribute("bookingView", bv);
        request.setAttribute("payments", payments);
        request.setAttribute("rentalPaid", rentalPaid);
        request.setAttribute("deposit", depositDAO.getDepositByBooking(bookingId));
        request.setAttribute("returnRecord", returnRecordDAO.getReturnRecordByBooking(bookingId));
        request.setAttribute("existingReview", reviewDAO.getReviewByBooking(bookingId));
        request.setAttribute("disputes", disputeDAO.getDisputesByBooking(bookingId));

        request.getRequestDispatcher("/WEB-INF/views/customer/booking-detail.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User customer = (User) request.getSession(false).getAttribute("currentUser");
        Integer bookingId = ValidationUtil.parsePositiveInt(request.getParameter("bookingId"));
        String ctx = request.getContextPath();

        if (bookingId == null) {
            response.sendRedirect(ctx + "/customer/bookings?error=" + encode("Invalid booking ID."));
            return;
        }

        try {
            if (rentalService.cancelConfirmedBooking(bookingId, customer.getUserId(), false)) {
                response.sendRedirect(ctx + "/customer/booking/detail?id=" + bookingId + "&success=" + encode("Booking cancelled."));
            } else {
                response.sendRedirect(ctx + "/customer/booking/detail?id=" + bookingId + "&error=" + encode("Could not cancel booking."));
            }
        } catch (Exception e) {
            response.sendRedirect(ctx + "/customer/booking/detail?id=" + bookingId + "&error=" + encode(e.getMessage()));
        }
    }

    private String encode(String msg) {
        return URLEncoder.encode(msg == null ? "Action failed" : msg, StandardCharsets.UTF_8);
    }
}

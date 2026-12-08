package com.rentora.servlet;

import com.rentora.dao.BookingDAO;
import com.rentora.dao.DepositDAO;
import com.rentora.dao.DisputeDAO;
import com.rentora.dao.PaymentDAO;
import com.rentora.dao.ReturnRecordDAO;
import com.rentora.model.BookingView;
import com.rentora.model.Payment;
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
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(urlPatterns = {
        "/owner/bookings",
        "/owner/booking/detail",
        "/owner/booking/pickup",
        "/owner/booking/return",
        "/owner/booking/inspect",
        "/owner/booking/confirm-cash",
        "/owner/booking/cancel"
})
@MultipartConfig(maxFileSize = UploadUtil.MAX_IMAGE_BYTES, maxRequestSize = UploadUtil.MAX_IMAGE_BYTES + 1024 * 1024)
public class OwnerBookingServlet extends HttpServlet {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final DepositDAO depositDAO = new DepositDAO();
    private final ReturnRecordDAO returnRecordDAO = new ReturnRecordDAO();
    private final DisputeDAO disputeDAO = new DisputeDAO();
    private final RentalService rentalService = new RentalService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User owner = (User) request.getSession(false).getAttribute("currentUser");
        String path = request.getServletPath();

        if ("/owner/bookings".equals(path)) {
            request.setAttribute("bookings", bookingDAO.getBookingViewsByOwner(owner.getUserId()));
            request.getRequestDispatcher("/WEB-INF/views/owner/bookings.jsp").forward(request, response);
            return;
        }

        Integer bookingId = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        if (bookingId == null) {
            response.sendRedirect(request.getContextPath() + "/owner/bookings");
            return;
        }
        BookingView bv = bookingDAO.getBookingViewById(bookingId);
        if (bv == null || bv.getOwnerId() != owner.getUserId()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
            return;
        }

        request.setAttribute("bookingView", bv);
        request.setAttribute("payments", paymentDAO.getPaymentsByBooking(bookingId));
        request.setAttribute("deposit", depositDAO.getDepositByBooking(bookingId));
        request.setAttribute("returnRecord", returnRecordDAO.getReturnRecordByBooking(bookingId));
        request.setAttribute("disputes", disputeDAO.getDisputesByBooking(bookingId));
        request.getRequestDispatcher("/WEB-INF/views/owner/booking-detail.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String contentType = request.getContentType();
        if (contentType != null && contentType.toLowerCase().startsWith("multipart/form-data")) {
            if (!ValidationUtil.isValidCsrfToken(request)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid security token.");
                return;
            }
        }

        User owner = (User) request.getSession(false).getAttribute("currentUser");
        String path = request.getServletPath();
        String ctx = request.getContextPath();
        Integer bookingId = ValidationUtil.parsePositiveInt(request.getParameter("bookingId"));

        if (bookingId == null) {
            response.sendRedirect(ctx + "/owner/bookings?error=" + encode("Invalid booking ID."));
            return;
        }

        BookingView bv = bookingDAO.getBookingViewById(bookingId);
        if (bv == null || bv.getOwnerId() != owner.getUserId()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
            return;
        }

        try {
            if ("/owner/booking/pickup".equals(path)) {
                String condition = ValidationUtil.trimOrNull(request.getParameter("conditionAtPickup"));
                String notes = ValidationUtil.trimOrNull(request.getParameter("pickupNotes"));
                String photoPath = null;
                Part part = request.getPart("pickupPhoto");
                if (part != null && part.getSize() > 0) {
                    photoPath = UploadUtil.saveValidatedImage(part, "evidence");
                }
                rentalService.recordPickup(bookingId, owner.getUserId(), condition, notes, photoPath);
                response.sendRedirect(ctx + "/owner/booking/detail?id=" + bookingId + "&success=" + encode("Pickup recorded. Booking is now ONGOING."));
            } else if ("/owner/booking/return".equals(path)) {
                String condition = ValidationUtil.trimOrNull(request.getParameter("conditionAtReturn"));
                String notes = ValidationUtil.trimOrNull(request.getParameter("returnNotes"));
                boolean damage = "on".equals(request.getParameter("damageReported"))
                        || "true".equals(request.getParameter("damageReported"));
                String photoPath = null;
                Part part = request.getPart("returnPhoto");
                if (part != null && part.getSize() > 0) {
                    photoPath = UploadUtil.saveValidatedImage(part, "evidence");
                }
                rentalService.recordReturn(bookingId, owner.getUserId(), condition, notes, photoPath, damage);
                response.sendRedirect(ctx + "/owner/booking/detail?id=" + bookingId + "&success=" + encode("Return condition recorded. Complete inspection & settle deposit next."));
            } else if ("/owner/booking/inspect".equals(path)) {
                String inspectionStatus = ValidationUtil.trimOrNull(request.getParameter("inspectionStatus"));
                BigDecimal deduction = ValidationUtil.parseNonNegativeDecimal(request.getParameter("deductedAmount"));
                rentalService.completeInspectionAndSettle(
                        bookingId, owner.getUserId(), false, inspectionStatus,
                        deduction == null ? BigDecimal.ZERO : deduction);
                response.sendRedirect(ctx + "/owner/booking/detail?id=" + bookingId + "&success=" + encode("Inspection completed, deposit settled, and booking marked COMPLETED."));
            } else if ("/owner/booking/confirm-cash".equals(path)) {
                Integer paymentId = ValidationUtil.parsePositiveInt(request.getParameter("paymentId"));
                Payment p = paymentId == null ? null : paymentDAO.getPaymentById(paymentId);
                if (p == null || p.getBookingId() != bookingId || !"CASH".equals(p.getPaymentMethod())) {
                    throw new IllegalArgumentException("Invalid cash payment record.");
                }
                if (rentalService.confirmCashPayment(paymentId)) {
                    response.sendRedirect(ctx + "/owner/booking/detail?id=" + bookingId + "&success=" + encode("Cash payment confirmed."));
                } else {
                    response.sendRedirect(ctx + "/owner/booking/detail?id=" + bookingId + "&error=" + encode("Payment could not be confirmed."));
                }
            } else if ("/owner/booking/cancel".equals(path)) {
                if (rentalService.cancelConfirmedBooking(bookingId, owner.getUserId(), false)) {
                    response.sendRedirect(ctx + "/owner/booking/detail?id=" + bookingId + "&success=" + encode("Booking cancelled."));
                } else {
                    response.sendRedirect(ctx + "/owner/booking/detail?id=" + bookingId + "&error=" + encode("Could not cancel booking."));
                }
            }
        } catch (Exception e) {
            response.sendRedirect(ctx + "/owner/booking/detail?id=" + bookingId + "&error=" + encode(e.getMessage()));
        }
    }

    private String encode(String msg) {
        return URLEncoder.encode(msg == null ? "Action failed" : msg, StandardCharsets.UTF_8);
    }
}

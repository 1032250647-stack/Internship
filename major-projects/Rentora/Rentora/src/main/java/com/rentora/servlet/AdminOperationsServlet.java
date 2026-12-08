package com.rentora.servlet;

import com.rentora.dao.BookingDAO;
import com.rentora.dao.DepositDAO;
import com.rentora.dao.DisputeDAO;
import com.rentora.dao.PaymentDAO;
import com.rentora.dao.ReturnRecordDAO;
import com.rentora.model.User;
import com.rentora.service.RentalService;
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
        "/admin/operations",
        "/admin/disputes",
        "/admin/dispute/update",
        "/admin/booking/inspect",
        "/admin/payment/confirm"
})
public class AdminOperationsServlet extends HttpServlet {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final DepositDAO depositDAO = new DepositDAO();
    private final ReturnRecordDAO returnRecordDAO = new ReturnRecordDAO();
    private final DisputeDAO disputeDAO = new DisputeDAO();
    private final RentalService rentalService = new RentalService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        if ("/admin/disputes".equals(path)) {
            request.setAttribute("disputes", disputeDAO.getAllDisputes());
            request.getRequestDispatcher("/WEB-INF/views/admin/disputes.jsp").forward(request, response);
            return;
        }

        request.setAttribute("bookings", bookingDAO.getAllBookingViews());
        request.setAttribute("payments", paymentDAO.getAllPayments());
        request.setAttribute("deposits", depositDAO.getAllDeposits());
        request.setAttribute("returnRecords", returnRecordDAO.getAllReturnRecords());
        request.getRequestDispatcher("/WEB-INF/views/admin/operations.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User admin = (User) request.getSession(false).getAttribute("currentUser");
        String path = request.getServletPath();
        String ctx = request.getContextPath();

        if ("/admin/dispute/update".equals(path)) {
            Integer disputeId = ValidationUtil.parsePositiveInt(request.getParameter("disputeId"));
            String status = ValidationUtil.trimOrNull(request.getParameter("disputeStatus"));
            String remarks = ValidationUtil.trimOrNull(request.getParameter("adminRemarks"));
            if (disputeId != null && disputeDAO.updateDisputeStatus(disputeId, status, remarks)) {
                response.sendRedirect(ctx + "/admin/disputes?success=" + encode("Dispute #" + disputeId + " updated to " + status + "."));
            } else {
                response.sendRedirect(ctx + "/admin/disputes?error=" + encode("Could not update dispute (already finalized or invalid status)."));
            }
            return;
        }

        if ("/admin/booking/inspect".equals(path)) {
            Integer bookingId = ValidationUtil.parsePositiveInt(request.getParameter("bookingId"));
            String inspectionStatus = ValidationUtil.trimOrNull(request.getParameter("inspectionStatus"));
            BigDecimal deduction = ValidationUtil.parseNonNegativeDecimal(request.getParameter("deductedAmount"));
            try {
                if (bookingId == null) {
                    throw new IllegalArgumentException("Invalid booking ID.");
                }
                rentalService.completeInspectionAndSettle(
                        bookingId, admin.getUserId(), true, inspectionStatus,
                        deduction == null ? BigDecimal.ZERO : deduction);
                response.sendRedirect(ctx + "/admin/operations?success=" + encode("Booking #" + bookingId + " inspection completed & settled."));
            } catch (Exception e) {
                response.sendRedirect(ctx + "/admin/operations?error=" + encode(e.getMessage()));
            }
            return;
        }

        if ("/admin/payment/confirm".equals(path)) {
            Integer paymentId = ValidationUtil.parsePositiveInt(request.getParameter("paymentId"));
            try {
                if (paymentId != null && rentalService.confirmCashPayment(paymentId)) {
                    response.sendRedirect(ctx + "/admin/operations?success=" + encode("Payment #" + paymentId + " confirmed."));
                } else {
                    response.sendRedirect(ctx + "/admin/operations?error=" + encode("Could not confirm payment."));
                }
            } catch (Exception e) {
                response.sendRedirect(ctx + "/admin/operations?error=" + encode(e.getMessage()));
            }
        }
    }

    private String encode(String msg) {
        return URLEncoder.encode(msg == null ? "Action failed" : msg, StandardCharsets.UTF_8);
    }
}

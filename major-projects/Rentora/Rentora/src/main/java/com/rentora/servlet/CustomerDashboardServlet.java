package com.rentora.servlet;

import com.rentora.dao.BookingDAO;
import com.rentora.dao.DisputeDAO;
import com.rentora.dao.RentalRequestDAO;
import com.rentora.dao.ReviewDAO;
import com.rentora.model.BookingView;
import com.rentora.model.RentalRequestView;
import com.rentora.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/customer/dashboard")
public class CustomerDashboardServlet extends HttpServlet {

    private final RentalRequestDAO requestDAO = new RentalRequestDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final DisputeDAO disputeDAO = new DisputeDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User customer = (User) request.getSession(false).getAttribute("currentUser");
        int cid = customer.getUserId();

        List<RentalRequestView> requests = requestDAO.getRequestViewsByCustomer(cid);
        List<BookingView> bookings = bookingDAO.getBookingViewsByCustomer(cid);

        long pendingCount = requests.stream().filter(r -> "PENDING".equals(r.getRequest().getRequestStatus())).count();
        long activeBookings = bookings.stream().filter(b ->
                "CONFIRMED".equals(b.getBooking().getBookingStatus()) ||
                "ONGOING".equals(b.getBooking().getBookingStatus())).count();

        request.setAttribute("requests", requests.size() > 5 ? requests.subList(0, 5) : requests);
        request.setAttribute("bookings", bookings.size() > 5 ? bookings.subList(0, 5) : bookings);
        request.setAttribute("totalRequests", requests.size());
        request.setAttribute("pendingRequests", pendingCount);
        request.setAttribute("totalBookings", bookings.size());
        request.setAttribute("activeBookings", activeBookings);
        request.setAttribute("reviewCount", reviewDAO.getReviewsByCustomer(cid).size());
        request.setAttribute("disputeCount", disputeDAO.getDisputesByUser(cid).size());

        request.getRequestDispatcher("/WEB-INF/views/customer/dashboard.jsp").forward(request, response);
    }
}

package com.rentora.servlet;

import com.rentora.dao.BookingDAO;
import com.rentora.dao.DisputeDAO;
import com.rentora.dao.EquipmentDAO;
import com.rentora.dao.RentalRequestDAO;
import com.rentora.dao.ReviewDAO;
import com.rentora.model.BookingView;
import com.rentora.model.EquipmentView;
import com.rentora.model.RentalRequestView;
import com.rentora.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"/owner/dashboard", "/owner/pending"})
public class OwnerDashboardServlet extends HttpServlet {

    private final EquipmentDAO equipmentDAO = new EquipmentDAO();
    private final RentalRequestDAO requestDAO = new RentalRequestDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final DisputeDAO disputeDAO = new DisputeDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User owner = (User) request.getSession(false).getAttribute("currentUser");
        String path = request.getServletPath();

        if ("/owner/pending".equals(path)) {
            if ("ACTIVE".equals(owner.getAccountStatus())) {
                response.sendRedirect(request.getContextPath() + "/owner/dashboard");
                return;
            }
            request.getRequestDispatcher("/WEB-INF/views/owner/pending.jsp").forward(request, response);
            return;
        }

        int oid = owner.getUserId();
        List<EquipmentView> equipmentList = equipmentDAO.getEquipmentViewsByOwner(oid);
        List<RentalRequestView> requests = requestDAO.getRequestViewsByOwner(oid);
        List<BookingView> bookings = bookingDAO.getBookingViewsByOwner(oid);

        long pendingRequests = requests.stream().filter(r -> "PENDING".equals(r.getRequest().getRequestStatus())).count();
        long activeBookings = bookings.stream().filter(b ->
                "CONFIRMED".equals(b.getBooking().getBookingStatus()) ||
                "ONGOING".equals(b.getBooking().getBookingStatus())).count();

        request.setAttribute("equipmentCount", equipmentList.size());
        request.setAttribute("pendingRequests", pendingRequests);
        request.setAttribute("activeBookings", activeBookings);
        request.setAttribute("recentRequests", requests.size() > 5 ? requests.subList(0, 5) : requests);
        request.setAttribute("recentBookings", bookings.size() > 5 ? bookings.subList(0, 5) : bookings);
        request.setAttribute("reviews", reviewDAO.getReviewsByOwner(oid));
        request.setAttribute("disputes", disputeDAO.getDisputesByOwner(oid));

        request.getRequestDispatcher("/WEB-INF/views/owner/dashboard.jsp").forward(request, response);
    }
}

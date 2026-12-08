
package com.rentora.util;

import com.rentora.dao.BookingDAO;
import com.rentora.model.Booking;

import java.sql.Timestamp;
import java.util.List;

public class TestBookingDAO {

    public static void main(String[] args) {

        BookingDAO bookingDAO = new BookingDAO();
        int requestId = 1;
        int bookingId = bookingDAO.createBookingFromRequest(requestId);
        System.out.println("1. Booking creation: "
                + (bookingId != -1
                        ? "Successful. ID: " + bookingId
                        : "Failed"));
        if (bookingId == -1) {
            System.out.println(
                    "Check whether request ID " + requestId +
                            " exists and has APPROVED status.");
            return;
        }
        Booking booking = bookingDAO.getBookingById(bookingId);
        System.out.println("2. Retrieve booking: "
                + (booking != null ? "Successful" : "Failed"));
        if (booking != null) {
            System.out.println("   Booking amount: "
                    + booking.getFinalAmount());
        }
        List<Booking> customerBookings = bookingDAO.getBookingsByCustomer(2);
        System.out.println("3. Customer booking count: "
                + customerBookings.size());
        List<Booking> ownerBookings = bookingDAO.getBookingsByOwner(1);
        System.out.println("4. Owner booking count: "
                + ownerBookings.size());

        // 5. Update booking status
        boolean statusUpdated = bookingDAO.updateBookingStatus(
                bookingId, "ONGOING");

        System.out.println("5. Status update: "
                + (statusUpdated ? "Successful" : "Failed"));

        // 6. Record pickup and return dates
        boolean datesUpdated = bookingDAO.updatePickupAndReturn(
                bookingId,
                Timestamp.valueOf("2026-12-10 10:00:00"),
                Timestamp.valueOf("2026-12-11 10:00:00"));

        System.out.println("6. Pickup/return update: "
                + (datesUpdated ? "Successful" : "Failed"));

    }
}

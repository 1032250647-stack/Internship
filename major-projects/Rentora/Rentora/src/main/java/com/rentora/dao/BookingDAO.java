package com.rentora.dao;

import com.rentora.model.Booking;
import com.rentora.model.BookingView;
import com.rentora.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    // 1. Create booking from an approved rental request
    public int createBookingFromRequest(int requestId) {
        String checkSql = "SELECT total_amount, request_status FROM rental_requests WHERE request_id = ? FOR UPDATE";
        String insertSql = "INSERT INTO bookings (request_id, final_amount) VALUES (?, ?)";

        try (Connection connection = DBConnection.openConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement checkStatement = connection.prepareStatement(checkSql)) {
                    checkStatement.setInt(1, requestId);
                    try (ResultSet rs = checkStatement.executeQuery()) {
                        if (!rs.next() || !"APPROVED".equals(rs.getString("request_status"))) {
                            connection.rollback();
                            return -1;
                        }
                        BigDecimal amount = rs.getBigDecimal("total_amount");
                        try (PreparedStatement insertStatement = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                            insertStatement.setInt(1, requestId);
                            insertStatement.setBigDecimal(2, amount);
                            int rows = insertStatement.executeUpdate();
                            if (rows > 0) {
                                try (ResultSet keys = insertStatement.getGeneratedKeys()) {
                                    if (keys.next()) {
                                        int bookingId = keys.getInt(1);
                                        connection.commit();
                                        return bookingId;
                                    }
                                }
                            }
                        }
                    }
                }
                connection.rollback();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // 2. Get booking by ID
    public Booking getBookingById(int bookingId) {
        String sql = "SELECT * FROM bookings WHERE booking_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapBooking(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 3. Get bookings belonging to a customer
    public List<Booking> getBookingsByCustomer(int customerId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT b.* FROM bookings b " +
                "JOIN rental_requests rr ON b.request_id = rr.request_id " +
                "WHERE rr.customer_id = ? ORDER BY b.booking_date DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, customerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapBooking(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    // 4. Get bookings belonging to an owner's equipment
    public List<Booking> getBookingsByOwner(int ownerId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT b.* FROM bookings b " +
                "JOIN rental_requests rr ON b.request_id = rr.request_id " +
                "JOIN equipment e ON rr.equipment_id = e.equipment_id " +
                "WHERE e.owner_id = ? ORDER BY b.booking_date DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, ownerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapBooking(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    // 5. Update booking status enforcing valid transitions:
    // CONFIRMED -> ONGOING | CANCELLED, ONGOING -> COMPLETED
    public boolean updateBookingStatus(int bookingId, String targetStatus) {
        if (!"CONFIRMED".equals(targetStatus) &&
                !"ONGOING".equals(targetStatus) &&
                !"COMPLETED".equals(targetStatus) &&
                !"CANCELLED".equals(targetStatus)) {
            return false;
        }
        String requiredCurrent;
        switch (targetStatus) {
            case "ONGOING":
            case "CANCELLED":
                requiredCurrent = "CONFIRMED";
                break;
            case "COMPLETED":
                requiredCurrent = "ONGOING";
                break;
            default:
                return false;
        }

        String sql = "UPDATE bookings SET booking_status = ? WHERE booking_id = ? AND booking_status = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, targetStatus);
            statement.setInt(2, bookingId);
            statement.setString(3, requiredCurrent);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 6. Record actual pickup and return dates
    public boolean updatePickupAndReturn(int bookingId, Timestamp pickupDatetime, Timestamp returnDatetime) {
        String sql = "UPDATE bookings SET actual_pickup_datetime = ?, actual_return_datetime = ? WHERE booking_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, pickupDatetime);
            statement.setTimestamp(2, returnDatetime);
            statement.setInt(3, bookingId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // --- Joined Views for Customer / Owner / Admin ---

    private static final String VIEW_SELECT =
            "SELECT b.*, rr.customer_id, rr.equipment_id, rr.start_datetime, rr.end_datetime, " +
            "e.equipment_name, e.owner_id, e.security_deposit, " +
            "cu.full_name AS customer_name, cu.email AS customer_email, " +
            "ow.full_name AS owner_name " +
            "FROM bookings b " +
            "JOIN rental_requests rr ON b.request_id = rr.request_id " +
            "JOIN equipment e ON rr.equipment_id = e.equipment_id " +
            "JOIN users cu ON rr.customer_id = cu.user_id " +
            "JOIN users ow ON e.owner_id = ow.user_id ";

    public BookingView getBookingViewById(int bookingId) {
        String sql = VIEW_SELECT + "WHERE b.booking_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapBookingView(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<BookingView> getBookingViewsByCustomer(int customerId) {
        List<BookingView> list = new ArrayList<>();
        String sql = VIEW_SELECT + "WHERE rr.customer_id = ? ORDER BY b.booking_date DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, customerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    list.add(mapBookingView(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<BookingView> getBookingViewsByOwner(int ownerId) {
        List<BookingView> list = new ArrayList<>();
        String sql = VIEW_SELECT + "WHERE e.owner_id = ? ORDER BY b.booking_date DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, ownerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    list.add(mapBookingView(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<BookingView> getAllBookingViews() {
        List<BookingView> list = new ArrayList<>();
        String sql = VIEW_SELECT + "ORDER BY b.booking_date DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                list.add(mapBookingView(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Booking mapBooking(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setBookingId(rs.getInt("booking_id"));
        booking.setRequestId(rs.getInt("request_id"));
        booking.setBookingStatus(rs.getString("booking_status"));
        booking.setActualPickupDatetime(rs.getTimestamp("actual_pickup_datetime"));
        booking.setActualReturnDatetime(rs.getTimestamp("actual_return_datetime"));
        booking.setFinalAmount(rs.getBigDecimal("final_amount"));
        booking.setBookingDate(rs.getTimestamp("booking_date"));
        return booking;
    }

    private BookingView mapBookingView(ResultSet rs) throws SQLException {
        BookingView view = new BookingView();
        view.setBooking(mapBooking(rs));
        view.setEquipmentId(rs.getInt("equipment_id"));
        view.setEquipmentName(rs.getString("equipment_name"));
        view.setSecurityDeposit(rs.getBigDecimal("security_deposit"));
        view.setCustomerId(rs.getInt("customer_id"));
        view.setCustomerName(rs.getString("customer_name"));
        view.setCustomerEmail(rs.getString("customer_email"));
        view.setOwnerId(rs.getInt("owner_id"));
        view.setOwnerName(rs.getString("owner_name"));
        view.setStartDatetime(rs.getTimestamp("start_datetime"));
        view.setEndDatetime(rs.getTimestamp("end_datetime"));
        return view;
    }
}

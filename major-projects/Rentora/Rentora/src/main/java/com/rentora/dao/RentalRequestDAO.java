package com.rentora.dao;

import com.rentora.model.RentalRequest;
import com.rentora.model.RentalRequestView;
import com.rentora.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class RentalRequestDAO {

    // 1. Create a rental request
    public int createRentalRequest(RentalRequest request) {
        String sql = "INSERT INTO rental_requests " +
                "(customer_id, equipment_id, start_datetime, end_datetime, total_amount, request_status) " +
                "VALUES (?, ?, ?, ?, ?, 'PENDING')";

        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, request.getCustomerId());
            statement.setInt(2, request.getEquipmentId());
            statement.setTimestamp(3, request.getStartDatetime());
            statement.setTimestamp(4, request.getEndDatetime());
            statement.setBigDecimal(5, request.getTotalAmount());

            int rows = statement.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = statement.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // 2. Get rental request by ID
    public RentalRequest getRequestById(int requestId) {
        String sql = "SELECT * FROM rental_requests WHERE request_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, requestId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapRentalRequest(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 3. Get all requests made by a customer
    public List<RentalRequest> getRequestsByCustomer(int customerId) {
        List<RentalRequest> requests = new ArrayList<>();
        String sql = "SELECT * FROM rental_requests WHERE customer_id = ? ORDER BY request_date DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, customerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapRentalRequest(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    // 4. Get requests for an owner's equipment
    public List<RentalRequest> getRequestsByOwner(int ownerId) {
        List<RentalRequest> requests = new ArrayList<>();
        String sql = "SELECT rr.* FROM rental_requests rr " +
                "JOIN equipment e ON rr.equipment_id = e.equipment_id " +
                "WHERE e.owner_id = ? ORDER BY rr.request_date DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, ownerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapRentalRequest(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    // 5. Owner approves or rejects a pending request
    public boolean updateRequestStatus(int requestId, int ownerId, String status) {
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            return false;
        }
        String sql = "UPDATE rental_requests rr " +
                "JOIN equipment e ON rr.equipment_id = e.equipment_id " +
                "SET rr.request_status = ? " +
                "WHERE rr.request_id = ? AND e.owner_id = ? AND rr.request_status = 'PENDING'";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, requestId);
            statement.setInt(3, ownerId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 6. Customer cancels their own pending request
    public boolean cancelRequest(int requestId, int customerId) {
        String sql = "UPDATE rental_requests " +
                "SET request_status = 'CANCELLED' " +
                "WHERE request_id = ? AND customer_id = ? AND request_status = 'PENDING'";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, requestId);
            statement.setInt(2, customerId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // --- Joined Views for Customer / Owner / Admin ---

    private static final String VIEW_SELECT =
            "SELECT rr.*, e.equipment_name, e.owner_id, " +
            "cu.full_name AS customer_name, cu.email AS customer_email, " +
            "ow.full_name AS owner_name, b.booking_id " +
            "FROM rental_requests rr " +
            "JOIN equipment e ON rr.equipment_id = e.equipment_id " +
            "JOIN users cu ON rr.customer_id = cu.user_id " +
            "JOIN users ow ON e.owner_id = ow.user_id " +
            "LEFT JOIN bookings b ON b.request_id = rr.request_id ";

    public List<RentalRequestView> getRequestViewsByCustomer(int customerId) {
        List<RentalRequestView> list = new ArrayList<>();
        String sql = VIEW_SELECT + "WHERE rr.customer_id = ? ORDER BY rr.request_date DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, customerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRequestView(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<RentalRequestView> getRequestViewsByOwner(int ownerId) {
        List<RentalRequestView> list = new ArrayList<>();
        String sql = VIEW_SELECT + "WHERE e.owner_id = ? ORDER BY rr.request_date DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, ownerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRequestView(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<RentalRequestView> getAllRequestViews() {
        List<RentalRequestView> list = new ArrayList<>();
        String sql = VIEW_SELECT + "ORDER BY rr.request_date DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                list.add(mapRequestView(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private RentalRequest mapRentalRequest(ResultSet rs) throws SQLException {
        RentalRequest request = new RentalRequest();
        request.setRequestId(rs.getInt("request_id"));
        request.setCustomerId(rs.getInt("customer_id"));
        request.setEquipmentId(rs.getInt("equipment_id"));
        request.setStartDatetime(rs.getTimestamp("start_datetime"));
        request.setEndDatetime(rs.getTimestamp("end_datetime"));
        request.setTotalAmount(rs.getBigDecimal("total_amount"));
        request.setRequestStatus(rs.getString("request_status"));
        request.setRequestDate(rs.getTimestamp("request_date"));
        return request;
    }

    private RentalRequestView mapRequestView(ResultSet rs) throws SQLException {
        RentalRequestView view = new RentalRequestView();
        view.setRequest(mapRentalRequest(rs));
        view.setEquipmentName(rs.getString("equipment_name"));
        view.setCustomerName(rs.getString("customer_name"));
        view.setCustomerEmail(rs.getString("customer_email"));
        view.setOwnerName(rs.getString("owner_name"));
        view.setOwnerId(rs.getInt("owner_id"));
        int bookingId = rs.getInt("booking_id");
        if (!rs.wasNull()) {
            view.setBookingId(bookingId);
        }
        return view;
    }
}

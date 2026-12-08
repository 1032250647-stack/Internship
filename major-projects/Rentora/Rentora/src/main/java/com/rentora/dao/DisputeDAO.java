package com.rentora.dao;

import com.rentora.model.Dispute;
import com.rentora.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class DisputeDAO {

    // 1. Create a dispute
    public int createDispute(Dispute dispute) {
        String sql = "INSERT INTO disputes " +
                "(booking_id, reported_by, dispute_type, description, evidence_photos, dispute_status) " +
                "VALUES (?, ?, ?, ?, ?, 'OPEN')";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, dispute.getBookingId());
            statement.setInt(2, dispute.getReportedBy());
            statement.setString(3, dispute.getDisputeType());
            statement.setString(4, dispute.getDescription());
            statement.setString(5, dispute.getEvidencePhotos());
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

    // 2. Get dispute by ID
    public Dispute getDisputeById(int disputeId) {
        String sql = "SELECT * FROM disputes WHERE dispute_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, disputeId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapDispute(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 3. Get disputes reported by a user
    public List<Dispute> getDisputesByUser(int userId) {
        List<Dispute> disputes = new ArrayList<>();
        String sql = "SELECT * FROM disputes WHERE reported_by = ? ORDER BY created_at DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    disputes.add(mapDispute(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return disputes;
    }

    // Get disputes for bookings belonging to an owner's equipment
    public List<Dispute> getDisputesByOwner(int ownerId) {
        List<Dispute> disputes = new ArrayList<>();
        String sql = "SELECT d.* FROM disputes d " +
                "JOIN bookings b ON d.booking_id = b.booking_id " +
                "JOIN rental_requests rr ON b.request_id = rr.request_id " +
                "JOIN equipment e ON rr.equipment_id = e.equipment_id " +
                "WHERE e.owner_id = ? OR d.reported_by = ? ORDER BY d.created_at DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, ownerId);
            statement.setInt(2, ownerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    disputes.add(mapDispute(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return disputes;
    }

    // 4. Get disputes for a booking
    public List<Dispute> getDisputesByBooking(int bookingId) {
        List<Dispute> disputes = new ArrayList<>();
        String sql = "SELECT * FROM disputes WHERE booking_id = ? ORDER BY created_at DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    disputes.add(mapDispute(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return disputes;
    }

    // 5. Get all disputes (admin)
    public List<Dispute> getAllDisputes() {
        List<Dispute> disputes = new ArrayList<>();
        String sql = "SELECT * FROM disputes ORDER BY created_at DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                disputes.add(mapDispute(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return disputes;
    }

    // 6. Update dispute status and admin remarks
    public boolean updateDisputeStatus(int disputeId, String status, String adminRemarks) {
        if (!"UNDER_REVIEW".equals(status) && !"RESOLVED".equals(status) && !"REJECTED".equals(status)) {
            return false;
        }
        String sql = "UPDATE disputes SET dispute_status = ?, admin_remarks = ?, resolution_date = ? " +
                "WHERE dispute_id = ? AND dispute_status IN ('OPEN', 'UNDER_REVIEW')";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setString(2, adminRemarks);
            if ("RESOLVED".equals(status) || "REJECTED".equals(status)) {
                statement.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            } else {
                statement.setTimestamp(3, null);
            }
            statement.setInt(4, disputeId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Dispute mapDispute(ResultSet rs) throws SQLException {
        Dispute dispute = new Dispute();
        dispute.setDisputeId(rs.getInt("dispute_id"));
        dispute.setBookingId(rs.getInt("booking_id"));
        dispute.setReportedBy(rs.getInt("reported_by"));
        dispute.setDisputeType(rs.getString("dispute_type"));
        dispute.setDescription(rs.getString("description"));
        dispute.setEvidencePhotos(rs.getString("evidence_photos"));
        dispute.setDisputeStatus(rs.getString("dispute_status"));
        dispute.setAdminRemarks(rs.getString("admin_remarks"));
        dispute.setResolutionDate(rs.getTimestamp("resolution_date"));
        dispute.setCreatedAt(rs.getTimestamp("created_at"));
        return dispute;
    }
}

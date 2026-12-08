package com.rentora.service;

import com.rentora.model.DashboardStats;
import com.rentora.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminService {

    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();
        try (Connection conn = DBConnection.openConnection()) {
            stats.setTotalUsers(queryCount(conn, "SELECT COUNT(*) FROM users"));
            stats.setPendingOwners(queryCount(conn, "SELECT COUNT(*) FROM users WHERE role = 'OWNER' AND account_status = 'PENDING'"));
            stats.setTotalEquipment(queryCount(conn, "SELECT COUNT(*) FROM equipment"));
            stats.setPendingEquipment(queryCount(conn, "SELECT COUNT(*) FROM equipment WHERE approval_status = 'PENDING'"));
            stats.setActiveCategories(queryCount(conn, "SELECT COUNT(*) FROM categories WHERE status = 'ACTIVE'"));
            stats.setTotalBookings(queryCount(conn, "SELECT COUNT(*) FROM bookings"));
            stats.setActiveBookings(queryCount(conn, "SELECT COUNT(*) FROM bookings WHERE booking_status IN ('CONFIRMED', 'ONGOING')"));
            stats.setOpenDisputes(queryCount(conn, "SELECT COUNT(*) FROM disputes WHERE dispute_status IN ('OPEN', 'UNDER_REVIEW')"));
            stats.setPendingInspections(queryCount(conn, "SELECT COUNT(*) FROM return_records WHERE inspection_status = 'PENDING' AND condition_at_return IS NOT NULL"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }

    private int queryCount(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}

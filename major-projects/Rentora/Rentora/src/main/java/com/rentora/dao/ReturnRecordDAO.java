
package com.rentora.dao;

import com.rentora.model.ReturnRecord;
import com.rentora.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.List;

public class ReturnRecordDAO {

    // 1. Record equipment condition at pickup
    public int createReturnRecord(ReturnRecord record) {

        String sql = "INSERT INTO return_records " +
                "(booking_id, condition_at_pickup, pickup_notes, " +
                "pickup_photos, inspection_status) " +
                "VALUES (?, ?, ?, ?, 'PENDING')";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, record.getBookingId());
            statement.setString(2, record.getConditionAtPickup());
            statement.setString(3, record.getPickupNotes());
            statement.setString(4, record.getPickupPhotos());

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

    // 2. Get return record by ID
    public ReturnRecord getReturnRecordById(int returnId) {

        String sql = "SELECT * FROM return_records WHERE return_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, returnId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapReturnRecord(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // 3. Get return record by booking ID
    public ReturnRecord getReturnRecordByBooking(int bookingId) {

        String sql = "SELECT * FROM return_records WHERE booking_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, bookingId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapReturnRecord(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // 4. Record equipment condition after return
    public boolean recordEquipmentReturn(int bookingId,
            String conditionAtReturn,
            String returnNotes,
            String returnPhotos,
            boolean damageReported) {

        String inspectionStatus = damageReported ? "DAMAGE_REPORTED" : "PENDING";

        String sql = "UPDATE return_records SET " +
                "condition_at_return = ?, " +
                "return_notes = ?, " +
                "return_photos = ?, " +
                "damage_reported = ?, " +
                "returned_at = ?, " +
                "inspection_status = ? " +
                "WHERE booking_id = ? " +
                "AND condition_at_return IS NULL";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, conditionAtReturn);
            statement.setString(2, returnNotes);
            statement.setString(3, returnPhotos);
            statement.setBoolean(4, damageReported);
            statement.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            statement.setString(6, inspectionStatus);
            statement.setInt(7, bookingId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // 5. Update admin inspection status
    public boolean updateInspectionStatus(int returnId, String status) {

        if (!"ACCEPTED".equals(status) &&
                !"DAMAGE_REPORTED".equals(status)) {
            return false;
        }

        String sql = "UPDATE return_records SET inspection_status = ? " +
                "WHERE return_id = ? " +
                "AND condition_at_return IS NOT NULL";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, returnId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // 6. Get all return records
    public List<ReturnRecord> getAllReturnRecords() {

        List<ReturnRecord> records = new ArrayList<>();

        String sql = "SELECT * FROM return_records ORDER BY created_at DESC";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                records.add(mapReturnRecord(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return records;
    }

    // 7. Convert ResultSet into ReturnRecord object
    private ReturnRecord mapReturnRecord(ResultSet rs)
            throws SQLException {

        ReturnRecord record = new ReturnRecord();

        record.setReturnId(rs.getInt("return_id"));
        record.setBookingId(rs.getInt("booking_id"));

        record.setConditionAtPickup(
                rs.getString("condition_at_pickup"));

        record.setConditionAtReturn(
                rs.getString("condition_at_return"));

        record.setPickupNotes(rs.getString("pickup_notes"));
        record.setReturnNotes(rs.getString("return_notes"));

        record.setPickupPhotos(rs.getString("pickup_photos"));
        record.setReturnPhotos(rs.getString("return_photos"));

        record.setDamageReported(rs.getBoolean("damage_reported"));

        record.setReturnedAt(rs.getTimestamp("returned_at"));

        record.setInspectionStatus(
                rs.getString("inspection_status"));

        record.setCreatedAt(rs.getTimestamp("created_at"));

        return record;
    }
}

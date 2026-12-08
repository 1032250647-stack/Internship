package com.rentora.dao;

import com.rentora.model.EquipmentAvailability;
import com.rentora.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class EquipmentAvailabilityDAO {

    // 1. Add an availability period
    public int addAvailability(EquipmentAvailability availability) {
        if (!isValidPeriod(availability.getStartDatetime(), availability.getEndDatetime())) {
            return -1;
        }
        String status = availability.getAvailabilityStatus();
        if (!"AVAILABLE".equals(status) && !"BLOCKED".equals(status) && !"MAINTENANCE".equals(status)) {
            return -1;
        }

        String sql = "INSERT INTO equipment_availability " +
                "(equipment_id, start_datetime, end_datetime, availability_status, reason) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, availability.getEquipmentId());
            statement.setTimestamp(2, availability.getStartDatetime());
            statement.setTimestamp(3, availability.getEndDatetime());
            statement.setString(4, status);
            statement.setString(5, availability.getReason());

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

    // 2. Get availability by ID
    public EquipmentAvailability getAvailabilityById(int availabilityId) {
        String sql = "SELECT * FROM equipment_availability WHERE availability_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, availabilityId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapAvailability(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 3. Get all availability periods for equipment
    public List<EquipmentAvailability> getAvailabilityByEquipment(int equipmentId) {
        List<EquipmentAvailability> records = new ArrayList<>();
        String sql = "SELECT * FROM equipment_availability WHERE equipment_id = ? ORDER BY start_datetime";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, equipmentId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    records.add(mapAvailability(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }

    // 4. Check if equipment is available for a requested period (checks BLOCKED/MAINTENANCE AND active bookings)
    public boolean isEquipmentAvailable(int equipmentId, Timestamp requestedStart, Timestamp requestedEnd) {
        try (Connection connection = DBConnection.openConnection()) {
            return isEquipmentAvailable(connection, equipmentId, requestedStart, requestedEnd);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Transactional availability check: verifies no overlapping BLOCKED/MAINTENANCE periods
     * and no overlapping CONFIRMED/ONGOING bookings for the same equipment.
     */
    public boolean isEquipmentAvailable(Connection connection, int equipmentId,
                                        Timestamp requestedStart, Timestamp requestedEnd) throws SQLException {
        if (!isValidPeriod(requestedStart, requestedEnd)) {
            return false;
        }

        String blockSql = "SELECT COUNT(*) FROM equipment_availability " +
                "WHERE equipment_id = ? " +
                "AND availability_status IN ('BLOCKED', 'MAINTENANCE') " +
                "AND start_datetime < ? AND end_datetime > ?";

        try (PreparedStatement statement = connection.prepareStatement(blockSql)) {
            statement.setInt(1, equipmentId);
            statement.setTimestamp(2, requestedEnd);
            statement.setTimestamp(3, requestedStart);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return false;
                }
            }
        }

        String bookingSql = "SELECT COUNT(*) FROM bookings b " +
                "JOIN rental_requests rr ON b.request_id = rr.request_id " +
                "WHERE rr.equipment_id = ? " +
                "AND b.booking_status IN ('CONFIRMED', 'ONGOING') " +
                "AND rr.start_datetime < ? AND rr.end_datetime > ?";

        try (PreparedStatement statement = connection.prepareStatement(bookingSql)) {
            statement.setInt(1, equipmentId);
            statement.setTimestamp(2, requestedEnd);
            statement.setTimestamp(3, requestedStart);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return false;
                }
            }
        }

        return true;
    }

    // 5. Update an availability period
    public boolean updateAvailability(EquipmentAvailability availability) {
        if (!isValidPeriod(availability.getStartDatetime(), availability.getEndDatetime())) {
            return false;
        }
        String status = availability.getAvailabilityStatus();
        if (!"AVAILABLE".equals(status) && !"BLOCKED".equals(status) && !"MAINTENANCE".equals(status)) {
            return false;
        }

        String sql = "UPDATE equipment_availability SET " +
                "start_datetime = ?, end_datetime = ?, availability_status = ?, reason = ? " +
                "WHERE availability_id = ? AND equipment_id = ?";

        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, availability.getStartDatetime());
            statement.setTimestamp(2, availability.getEndDatetime());
            statement.setString(3, status);
            statement.setString(4, availability.getReason());
            statement.setInt(5, availability.getAvailabilityId());
            statement.setInt(6, availability.getEquipmentId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 6. Delete an availability period
    public boolean deleteAvailability(int availabilityId, int equipmentId) {
        String sql = "DELETE FROM equipment_availability WHERE availability_id = ? AND equipment_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, availabilityId);
            statement.setInt(2, equipmentId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 7. Validate date period
    private boolean isValidPeriod(Timestamp start, Timestamp end) {
        return start != null && end != null && end.after(start);
    }

    // 8. Convert ResultSet into EquipmentAvailability object
    private EquipmentAvailability mapAvailability(ResultSet rs) throws SQLException {
        EquipmentAvailability availability = new EquipmentAvailability();
        availability.setAvailabilityId(rs.getInt("availability_id"));
        availability.setEquipmentId(rs.getInt("equipment_id"));
        availability.setStartDatetime(rs.getTimestamp("start_datetime"));
        availability.setEndDatetime(rs.getTimestamp("end_datetime"));
        availability.setAvailabilityStatus(rs.getString("availability_status"));
        availability.setReason(rs.getString("reason"));
        availability.setCreatedAt(rs.getTimestamp("created_at"));
        return availability;
    }
}

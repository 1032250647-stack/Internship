
package com.rentora.dao;

import com.rentora.model.EquipmentImage;
import com.rentora.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;

public class EquipmentImageDAO {

    // 1. Add an equipment image
    public int addImage(EquipmentImage image) {

        String sql = "INSERT INTO equipment_images " +
                "(equipment_id, image_path, is_primary) " +
                "VALUES (?, ?, ?)";

        Connection connection = null;

        try {
            connection = DBConnection.getConnection();
            connection.setAutoCommit(false);

            // If this is the primary image, clear the previous primary image
            if (image.isPrimary()) {
                String resetSql = "UPDATE equipment_images " +
                        "SET is_primary = FALSE WHERE equipment_id = ?";

                try (PreparedStatement resetStatement = connection.prepareStatement(resetSql)) {

                    resetStatement.setInt(1, image.getEquipmentId());
                    resetStatement.executeUpdate();
                }
            }

            try (PreparedStatement statement = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                statement.setInt(1, image.getEquipmentId());
                statement.setString(2, image.getImagePath());
                statement.setBoolean(3, image.isPrimary());

                int rows = statement.executeUpdate();

                if (rows > 0) {
                    try (ResultSet rs = statement.getGeneratedKeys()) {
                        if (rs.next()) {
                            int imageId = rs.getInt(1);
                            connection.commit();
                            return imageId;
                        }
                    }
                }
            }

            connection.rollback();

        } catch (SQLException e) {
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }
            }
            e.printStackTrace();

        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                    connection.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }

        return -1;
    }

    // 2. Get image by ID
    public EquipmentImage getImageById(int imageId) {

        String sql = "SELECT * FROM equipment_images WHERE image_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, imageId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapImage(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // 3. Get all images for equipment
    public List<EquipmentImage> getImagesByEquipment(int equipmentId) {

        List<EquipmentImage> images = new ArrayList<>();

        String sql = "SELECT * FROM equipment_images " +
                "WHERE equipment_id = ? ORDER BY is_primary DESC, uploaded_at DESC";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, equipmentId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    images.add(mapImage(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return images;
    }

    // 4. Get primary image for equipment
    public EquipmentImage getPrimaryImage(int equipmentId) {

        String sql = "SELECT * FROM equipment_images " +
                "WHERE equipment_id = ? AND is_primary = TRUE LIMIT 1";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, equipmentId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapImage(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // 5. Set a particular image as primary
    public boolean setPrimaryImage(int imageId, int equipmentId) {

        String resetSql = "UPDATE equipment_images " +
                "SET is_primary = FALSE WHERE equipment_id = ?";

        String updateSql = "UPDATE equipment_images " +
                "SET is_primary = TRUE " +
                "WHERE image_id = ? AND equipment_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try (PreparedStatement resetStatement = connection.prepareStatement(resetSql);
                    PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {

                resetStatement.setInt(1, equipmentId);
                resetStatement.executeUpdate();

                updateStatement.setInt(1, imageId);
                updateStatement.setInt(2, equipmentId);

                int rows = updateStatement.executeUpdate();

                if (rows > 0) {
                    connection.commit();
                    return true;
                }

                connection.rollback();
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // 6. Delete an image
    public boolean deleteImage(int imageId, int equipmentId) {

        String sql = "DELETE FROM equipment_images " +
                "WHERE image_id = ? AND equipment_id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, imageId);
            statement.setInt(2, equipmentId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // 7. Convert ResultSet into EquipmentImage object
    private EquipmentImage mapImage(ResultSet rs) throws SQLException {

        EquipmentImage image = new EquipmentImage();

        image.setImageId(rs.getInt("image_id"));
        image.setEquipmentId(rs.getInt("equipment_id"));
        image.setImagePath(rs.getString("image_path"));
        image.setPrimary(rs.getBoolean("is_primary"));
        image.setUploadedAt(rs.getTimestamp("uploaded_at"));

        return image;
    }
}

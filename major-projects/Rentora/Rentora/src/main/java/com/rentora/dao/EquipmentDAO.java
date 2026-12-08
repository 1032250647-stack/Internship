package com.rentora.dao;

import com.rentora.model.Equipment;
import com.rentora.model.EquipmentView;
import com.rentora.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDAO {

    // 1. Add new equipment
    public boolean addEquipment(Equipment equipment) {
        String sql = "INSERT INTO equipment "
                + "(owner_id, category_id, equipment_name, description, "
                + "brand, model, condition_status, rental_price, "
                + "price_unit, security_deposit, availability_status, "
                + "approval_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'AVAILABLE', 'PENDING')";

        try (Connection connection = DBConnection.openConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, equipment.getOwnerId());
            ps.setInt(2, equipment.getCategoryId());
            ps.setString(3, equipment.getEquipmentName());
            ps.setString(4, equipment.getDescription());
            ps.setString(5, equipment.getBrand());
            ps.setString(6, equipment.getModel());
            ps.setString(7, equipment.getConditionStatus());
            ps.setBigDecimal(8, equipment.getRentalPrice());
            ps.setString(9, equipment.getPriceUnit());
            ps.setBigDecimal(10, equipment.getSecurityDeposit());

            int rowsInserted = ps.executeUpdate();
            if (rowsInserted > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        equipment.setEquipmentId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 2. Get equipment by ID
    public Equipment getEquipmentById(int equipmentId) {
        String sql = "SELECT * FROM equipment WHERE equipment_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, equipmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapEquipment(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 3. Get all approved and available equipment
    public List<Equipment> getAllAvailableEquipment() {
        List<Equipment> equipmentList = new ArrayList<>();
        String sql = "SELECT * FROM equipment "
                + "WHERE approval_status = 'APPROVED' "
                + "AND availability_status = 'AVAILABLE' "
                + "ORDER BY created_at DESC";

        try (Connection connection = DBConnection.openConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                equipmentList.add(mapEquipment(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return equipmentList;
    }

    // 4. Get equipment by category
    public List<Equipment> getEquipmentByCategory(int categoryId) {
        List<Equipment> equipmentList = new ArrayList<>();
        String sql = "SELECT * FROM equipment "
                + "WHERE category_id = ? "
                + "AND approval_status = 'APPROVED' "
                + "AND availability_status = 'AVAILABLE'";

        try (Connection connection = DBConnection.openConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    equipmentList.add(mapEquipment(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return equipmentList;
    }

    // 5. Get all equipment listed by an owner
    public List<Equipment> getEquipmentByOwner(int ownerId) {
        List<Equipment> equipmentList = new ArrayList<>();
        String sql = "SELECT * FROM equipment WHERE owner_id = ? ORDER BY created_at DESC";

        try (Connection connection = DBConnection.openConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    equipmentList.add(mapEquipment(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return equipmentList;
    }

    // 6. Update equipment details (edited listings require admin approval again)
    public boolean updateEquipment(Equipment equipment) {
        String sql = "UPDATE equipment SET "
                + "category_id = ?, equipment_name = ?, description = ?, "
                + "brand = ?, model = ?, condition_status = ?, "
                + "rental_price = ?, price_unit = ?, security_deposit = ?, "
                + "approval_status = 'PENDING' "
                + "WHERE equipment_id = ? AND owner_id = ?";

        try (Connection connection = DBConnection.openConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, equipment.getCategoryId());
            ps.setString(2, equipment.getEquipmentName());
            ps.setString(3, equipment.getDescription());
            ps.setString(4, equipment.getBrand());
            ps.setString(5, equipment.getModel());
            ps.setString(6, equipment.getConditionStatus());
            ps.setBigDecimal(7, equipment.getRentalPrice());
            ps.setString(8, equipment.getPriceUnit());
            ps.setBigDecimal(9, equipment.getSecurityDeposit());
            ps.setInt(10, equipment.getEquipmentId());
            ps.setInt(11, equipment.getOwnerId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 7. Delete equipment belonging to an owner
    public boolean deleteEquipment(int equipmentId, int ownerId) {
        String sql = "DELETE FROM equipment WHERE equipment_id = ? AND owner_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, equipmentId);
            ps.setInt(2, ownerId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 8. Update equipment availability
    public boolean updateAvailability(int equipmentId, int ownerId, String availabilityStatus) {
        if (!"AVAILABLE".equals(availabilityStatus)
                && !"RENTED".equals(availabilityStatus)
                && !"MAINTENANCE".equals(availabilityStatus)
                && !"INACTIVE".equals(availabilityStatus)) {
            return false;
        }
        String sql = "UPDATE equipment SET availability_status = ? WHERE equipment_id = ? AND owner_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, availabilityStatus);
            ps.setInt(2, equipmentId);
            ps.setInt(3, ownerId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 9. Search approved and available equipment
    public List<Equipment> searchEquipment(String keyword) {
        List<Equipment> equipmentList = new ArrayList<>();
        String sql = "SELECT * FROM equipment "
                + "WHERE approval_status = 'APPROVED' "
                + "AND availability_status = 'AVAILABLE' "
                + "AND (equipment_name LIKE ? OR brand LIKE ? OR model LIKE ?)";

        try (Connection connection = DBConnection.openConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            String searchValue = "%" + (keyword == null ? "" : keyword) + "%";
            ps.setString(1, searchValue);
            ps.setString(2, searchValue);
            ps.setString(3, searchValue);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    equipmentList.add(mapEquipment(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return equipmentList;
    }

    // --- Marketplace & Admin View Queries ---

    private static final String VIEW_SELECT =
            "SELECT e.*, c.category_name, u.full_name AS owner_name, "
            + "(SELECT ei.image_path FROM equipment_images ei "
            + " WHERE ei.equipment_id = e.equipment_id ORDER BY ei.is_primary DESC, ei.uploaded_at DESC LIMIT 1) AS primary_image_path, "
            + "(SELECT COALESCE(AVG(r.rating), 0) FROM reviews r WHERE r.equipment_id = e.equipment_id) AS avg_rating, "
            + "(SELECT COUNT(*) FROM reviews r WHERE r.equipment_id = e.equipment_id) AS review_count "
            + "FROM equipment e "
            + "JOIN categories c ON e.category_id = c.category_id "
            + "JOIN users u ON e.owner_id = u.user_id ";

    public EquipmentView getEquipmentViewById(int equipmentId) {
        String sql = VIEW_SELECT + "WHERE e.equipment_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, equipmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapEquipmentView(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<EquipmentView> filterPublicEquipment(String keyword, Integer categoryId,
                                                     String conditionStatus, BigDecimal maxPrice,
                                                     String priceUnit, String sortBy) {
        List<EquipmentView> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(VIEW_SELECT)
                .append("WHERE e.approval_status = 'APPROVED' ")
                .append("AND e.availability_status = 'AVAILABLE' ")
                .append("AND c.status = 'ACTIVE' ")
                .append("AND u.account_status = 'ACTIVE' ");

        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (e.equipment_name LIKE ? OR e.brand LIKE ? OR e.model LIKE ? OR e.description LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (categoryId != null && categoryId > 0) {
            sql.append("AND e.category_id = ? ");
            params.add(categoryId);
        }
        if (conditionStatus != null && !conditionStatus.trim().isEmpty()) {
            sql.append("AND e.condition_status = ? ");
            params.add(conditionStatus.trim());
        }
        if (priceUnit != null && !priceUnit.trim().isEmpty()) {
            sql.append("AND e.price_unit = ? ");
            params.add(priceUnit.trim());
        }
        if (maxPrice != null && maxPrice.compareTo(BigDecimal.ZERO) > 0) {
            sql.append("AND e.rental_price <= ? ");
            params.add(maxPrice);
        }

        if ("price_asc".equals(sortBy)) {
            sql.append("ORDER BY e.rental_price ASC");
        } else if ("price_desc".equals(sortBy)) {
            sql.append("ORDER BY e.rental_price DESC");
        } else if ("rating".equals(sortBy)) {
            sql.append("ORDER BY avg_rating DESC, e.created_at DESC");
        } else {
            sql.append("ORDER BY e.created_at DESC");
        }

        try (Connection connection = DBConnection.openConnection();
             PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapEquipmentView(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<EquipmentView> getEquipmentViewsByOwner(int ownerId) {
        List<EquipmentView> list = new ArrayList<>();
        String sql = VIEW_SELECT + "WHERE e.owner_id = ? ORDER BY e.created_at DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapEquipmentView(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<EquipmentView> getPendingEquipmentViews() {
        List<EquipmentView> list = new ArrayList<>();
        String sql = VIEW_SELECT + "WHERE e.approval_status = 'PENDING' ORDER BY e.created_at ASC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapEquipmentView(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<EquipmentView> getAllEquipmentViews() {
        List<EquipmentView> list = new ArrayList<>();
        String sql = VIEW_SELECT + "ORDER BY e.created_at DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapEquipmentView(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateApprovalStatus(int equipmentId, String approvalStatus) {
        if (!"APPROVED".equals(approvalStatus) && !"REJECTED".equals(approvalStatus)) {
            return false;
        }
        String sql = "UPDATE equipment SET approval_status = ? WHERE equipment_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, approvalStatus);
            ps.setInt(2, equipmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Equipment mapEquipment(ResultSet rs) throws SQLException {
        Equipment equipment = new Equipment();
        equipment.setEquipmentId(rs.getInt("equipment_id"));
        equipment.setOwnerId(rs.getInt("owner_id"));
        equipment.setCategoryId(rs.getInt("category_id"));
        equipment.setEquipmentName(rs.getString("equipment_name"));
        equipment.setDescription(rs.getString("description"));
        equipment.setBrand(rs.getString("brand"));
        equipment.setModel(rs.getString("model"));
        equipment.setConditionStatus(rs.getString("condition_status"));
        equipment.setRentalPrice(rs.getBigDecimal("rental_price"));
        equipment.setPriceUnit(rs.getString("price_unit"));
        equipment.setSecurityDeposit(rs.getBigDecimal("security_deposit"));
        equipment.setAvailabilityStatus(rs.getString("availability_status"));
        equipment.setApprovalStatus(rs.getString("approval_status"));
        equipment.setCreatedAt(rs.getTimestamp("created_at"));
        return equipment;
    }

    private EquipmentView mapEquipmentView(ResultSet rs) throws SQLException {
        EquipmentView view = new EquipmentView();
        view.setEquipment(mapEquipment(rs));
        view.setCategoryName(rs.getString("category_name"));
        view.setOwnerName(rs.getString("owner_name"));
        view.setPrimaryImagePath(rs.getString("primary_image_path"));
        view.setAverageRating(rs.getDouble("avg_rating"));
        view.setReviewCount(rs.getInt("review_count"));
        return view;
    }
}

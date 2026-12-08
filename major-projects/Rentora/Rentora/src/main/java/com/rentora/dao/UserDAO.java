package com.rentora.dao;

import com.rentora.model.User;
import com.rentora.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User getUserById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection connection = DBConnection.openConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public User getUserByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection connection = DBConnection.openConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean registerUser(User user) {
        // Security: public registration must only allow CUSTOMER or OWNER, never ADMIN.
        String role = user.getRole();
        if (!"CUSTOMER".equals(role) && !"OWNER".equals(role)) {
            return false;
        }

        String sql = "INSERT INTO users "
                + "(full_name, email, password, phone, role, account_status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.openConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());

            String hashedPassword = org.mindrot.jbcrypt.BCrypt.hashpw(
                    user.getPassword(),
                    org.mindrot.jbcrypt.BCrypt.gensalt());

            ps.setString(3, hashedPassword);
            ps.setString(4, user.getPhone());
            ps.setString(5, role);
            ps.setString(6, "OWNER".equals(role) ? "PENDING" : "ACTIVE");

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public User loginUser(String email, String password) {
        User user = authenticateCredentials(email, password);
        if (user != null && "ACTIVE".equals(user.getAccountStatus())) {
            return user;
        }
        return null;
    }

    public User authenticateCredentials(String email, String password) {
        if (email == null || password == null || password.isEmpty()) {
            return null;
        }
        User user = getUserByEmail(email.trim());
        if (user == null || user.getPassword() == null) {
            return null;
        }
        String storedHash = user.getPassword();
        if (!storedHash.startsWith("$2a$") && !storedHash.startsWith("$2b$") && !storedHash.startsWith("$2y$")) {
            return null;
        }
        try {
            if (org.mindrot.jbcrypt.BCrypt.checkpw(password, storedHash)) {
                return user;
            }
        } catch (IllegalArgumentException ignored) {
            return null;
        }
        return null;
    }

    public boolean approveOwner(int userId) {
        String sql = "UPDATE users SET account_status = 'ACTIVE' "
                + "WHERE user_id = ? "
                + "AND role = 'OWNER' "
                + "AND account_status = 'PENDING'";

        try (Connection connection = DBConnection.openConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean rejectOwner(int userId) {
        String sql = "UPDATE users SET account_status = 'BLOCKED' "
                + "WHERE user_id = ? AND role = 'OWNER' AND account_status = 'PENDING'";
        try (Connection connection = DBConnection.openConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateAccountStatus(int userId, String status, int actingAdminId) {
        if (!"ACTIVE".equals(status) && !"BLOCKED".equals(status)) {
            return false;
        }
        if (userId == actingAdminId && "BLOCKED".equals(status)) {
            return false;
        }
        String sql = "UPDATE users SET account_status = ? WHERE user_id = ? AND role <> 'ADMIN'";
        try (Connection connection = DBConnection.openConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateProfile(int userId, String fullName, String phone) {
        String sql = "UPDATE users SET full_name = ?, phone = ? WHERE user_id = ?";
        try (Connection connection = DBConnection.openConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, phone);
            ps.setInt(3, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<User> getPendingOwners() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'OWNER' AND account_status = 'PENDING' ORDER BY created_at DESC";
        try (Connection connection = DBConnection.openConnection();
                PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        try (Connection connection = DBConnection.openConnection();
                PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));
        user.setAccountStatus(rs.getString("account_status"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }
}

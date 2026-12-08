package com.rentora.dao;

import com.rentora.model.Review;
import com.rentora.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    // 1. Add a review
    public int addReview(Review review) {
        if (review.getRating() < 1 || review.getRating() > 5) {
            return -1;
        }
        String sql = "INSERT INTO reviews (booking_id, customer_id, equipment_id, rating, review_comment) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, review.getBookingId());
            statement.setInt(2, review.getCustomerId());
            statement.setInt(3, review.getEquipmentId());
            statement.setInt(4, review.getRating());
            statement.setString(5, review.getReviewComment());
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

    // 2. Get review by ID
    public Review getReviewById(int reviewId) {
        String sql = "SELECT * FROM reviews WHERE review_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reviewId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapReview(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Review getReviewByBooking(int bookingId) {
        String sql = "SELECT * FROM reviews WHERE booking_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapReview(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 3. Get all reviews for an equipment item
    public List<Review> getReviewsByEquipment(int equipmentId) {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT * FROM reviews WHERE equipment_id = ? ORDER BY review_date DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, equipmentId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    reviews.add(mapReview(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reviews;
    }

    // 4. Get reviews written by a customer
    public List<Review> getReviewsByCustomer(int customerId) {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT * FROM reviews WHERE customer_id = ? ORDER BY review_date DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, customerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    reviews.add(mapReview(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reviews;
    }

    public List<Review> getReviewsByOwner(int ownerId) {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT r.* FROM reviews r JOIN equipment e ON r.equipment_id = e.equipment_id " +
                "WHERE e.owner_id = ? ORDER BY r.review_date DESC";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, ownerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    reviews.add(mapReview(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reviews;
    }

    // 5. Calculate average equipment rating
    public double getAverageRating(int equipmentId) {
        String sql = "SELECT AVG(rating) AS average_rating FROM reviews WHERE equipment_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, equipmentId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("average_rating");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    // 6. Update a review
    public boolean updateReview(Review review) {
        if (review.getRating() < 1 || review.getRating() > 5) {
            return false;
        }
        String sql = "UPDATE reviews SET rating = ?, review_comment = ? WHERE review_id = ? AND customer_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, review.getRating());
            statement.setString(2, review.getReviewComment());
            statement.setInt(3, review.getReviewId());
            statement.setInt(4, review.getCustomerId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 7. Delete a review
    public boolean deleteReview(int reviewId, int customerId) {
        String sql = "DELETE FROM reviews WHERE review_id = ? AND customer_id = ?";
        try (Connection connection = DBConnection.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reviewId);
            statement.setInt(2, customerId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Review mapReview(ResultSet rs) throws SQLException {
        Review review = new Review();
        review.setReviewId(rs.getInt("review_id"));
        review.setBookingId(rs.getInt("booking_id"));
        review.setCustomerId(rs.getInt("customer_id"));
        review.setEquipmentId(rs.getInt("equipment_id"));
        review.setRating(rs.getInt("rating"));
        review.setReviewComment(rs.getString("review_comment"));
        review.setReviewDate(rs.getTimestamp("review_date"));
        return review;
    }
}

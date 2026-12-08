
package com.rentora.util;

import com.rentora.dao.ReviewDAO;
import com.rentora.model.Review;

import java.util.List;

public class TestReviewDAO {

    public static void main(String[] args) {

        ReviewDAO reviewDAO = new ReviewDAO();

        // Verify these IDs against your database
        int bookingId = 1;
        int customerId = 2;
        int equipmentId = 1;

        // 1. Create review
        Review review = new Review();

        review.setBookingId(bookingId);
        review.setCustomerId(customerId);
        review.setEquipmentId(equipmentId);
        review.setRating(5);
        review.setReviewComment(
                "Excellent equipment. Very good condition!");

        int reviewId = reviewDAO.addReview(review);

        System.out.println("1. Review creation: "
                + (reviewId != -1
                        ? "Successful. ID: " + reviewId
                        : "Failed"));

        if (reviewId == -1) {
            return;
        }

        // 2. Retrieve review
        Review retrieved = reviewDAO.getReviewById(reviewId);

        System.out.println("2. Retrieve review: "
                + (retrieved != null ? "Successful" : "Failed"));

        // 3. Get equipment reviews
        List<Review> equipmentReviews = reviewDAO.getReviewsByEquipment(equipmentId);

        System.out.println("3. Equipment review count: "
                + equipmentReviews.size());

        // 4. Get customer reviews
        List<Review> customerReviews = reviewDAO.getReviewsByCustomer(customerId);

        System.out.println("4. Customer review count: "
                + customerReviews.size());

        // 5. Calculate average rating
        double averageRating = reviewDAO.getAverageRating(equipmentId);

        System.out.println("5. Average equipment rating: "
                + averageRating);

        // 6. Update review
        retrieved.setRating(4);
        retrieved.setReviewComment(
                "Good equipment. Had a minor issue.");

        boolean updated = reviewDAO.updateReview(retrieved);

        System.out.println("6. Review update: "
                + (updated ? "Successful" : "Failed"));

        // 7. Verify updated rating
        Review updatedReview = reviewDAO.getReviewById(reviewId);

        System.out.println("7. Updated rating: "
                + updatedReview.getRating());

        // 8. Delete test review
        boolean deleted = reviewDAO.deleteReview(reviewId, customerId);

        System.out.println("8. Test review deletion: "
                + (deleted ? "Successful" : "Failed"));
    }
}

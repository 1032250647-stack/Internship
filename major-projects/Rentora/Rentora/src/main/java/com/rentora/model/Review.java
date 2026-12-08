
package com.rentora.model;

import java.sql.Timestamp;

public class Review {

    private int reviewId;
    private int bookingId;
    private int customerId;
    private int equipmentId;
    private int rating;
    private String reviewComment;
    private Timestamp reviewDate;

    public Review() {
    }

    public Review(int reviewId, int bookingId, int customerId,
            int equipmentId, int rating,
            String reviewComment, Timestamp reviewDate) {

        this.reviewId = reviewId;
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.equipmentId = equipmentId;
        this.rating = rating;
        this.reviewComment = reviewComment;
        this.reviewDate = reviewDate;
    }

    public int getReviewId() {
        return reviewId;
    }

    public void setReviewId(int reviewId) {
        this.reviewId = reviewId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(int equipmentId) {
        this.equipmentId = equipmentId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getReviewComment() {
        return reviewComment;
    }

    public void setReviewComment(String reviewComment) {
        this.reviewComment = reviewComment;
    }

    public Timestamp getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(Timestamp reviewDate) {
        this.reviewDate = reviewDate;
    }
}

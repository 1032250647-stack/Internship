
package com.rentora.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Booking {

    private int bookingId;
    private int requestId;

    private String bookingStatus;

    private Timestamp actualPickupDatetime;
    private Timestamp actualReturnDatetime;

    private BigDecimal finalAmount;
    private Timestamp bookingDate;

    public Booking() {
    }

    public Booking(int bookingId, int requestId,
            String bookingStatus,
            Timestamp actualPickupDatetime,
            Timestamp actualReturnDatetime,
            BigDecimal finalAmount,
            Timestamp bookingDate) {

        this.bookingId = bookingId;
        this.requestId = requestId;
        this.bookingStatus = bookingStatus;
        this.actualPickupDatetime = actualPickupDatetime;
        this.actualReturnDatetime = actualReturnDatetime;
        this.finalAmount = finalAmount;
        this.bookingDate = bookingDate;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(String bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    public Timestamp getActualPickupDatetime() {
        return actualPickupDatetime;
    }

    public void setActualPickupDatetime(Timestamp actualPickupDatetime) {
        this.actualPickupDatetime = actualPickupDatetime;
    }

    public Timestamp getActualReturnDatetime() {
        return actualReturnDatetime;
    }

    public void setActualReturnDatetime(Timestamp actualReturnDatetime) {
        this.actualReturnDatetime = actualReturnDatetime;
    }

    public BigDecimal getFinalAmount() {
        return finalAmount;
    }

    public void setFinalAmount(BigDecimal finalAmount) {
        this.finalAmount = finalAmount;
    }

    public Timestamp getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(Timestamp bookingDate) {
        this.bookingDate = bookingDate;
    }
}

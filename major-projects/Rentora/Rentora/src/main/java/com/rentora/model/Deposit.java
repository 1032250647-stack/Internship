
package com.rentora.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Deposit {

    private int depositId;
    private int bookingId;
    private int paymentId;

    private BigDecimal depositAmount;
    private BigDecimal deductedAmount;
    private BigDecimal refundedAmount;

    private String depositStatus;

    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Deposit() {
    }

    public Deposit(int depositId, int bookingId, int paymentId,
            BigDecimal depositAmount,
            BigDecimal deductedAmount,
            BigDecimal refundedAmount,
            String depositStatus,
            Timestamp createdAt,
            Timestamp updatedAt) {

        this.depositId = depositId;
        this.bookingId = bookingId;
        this.paymentId = paymentId;
        this.depositAmount = depositAmount;
        this.deductedAmount = deductedAmount;
        this.refundedAmount = refundedAmount;
        this.depositStatus = depositStatus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getDepositId() {
        return depositId;
    }

    public void setDepositId(int depositId) {
        this.depositId = depositId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public BigDecimal getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(BigDecimal depositAmount) {
        this.depositAmount = depositAmount;
    }

    public BigDecimal getDeductedAmount() {
        return deductedAmount;
    }

    public void setDeductedAmount(BigDecimal deductedAmount) {
        this.deductedAmount = deductedAmount;
    }

    public BigDecimal getRefundedAmount() {
        return refundedAmount;
    }

    public void setRefundedAmount(BigDecimal refundedAmount) {
        this.refundedAmount = refundedAmount;
    }

    public String getDepositStatus() {
        return depositStatus;
    }

    public void setDepositStatus(String depositStatus) {
        this.depositStatus = depositStatus;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}


package com.rentora.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class RentalRequest {

    private int requestId;
    private int customerId;
    private int equipmentId;

    private Timestamp startDatetime;
    private Timestamp endDatetime;

    private BigDecimal totalAmount;

    private String requestStatus;
    private Timestamp requestDate;

    // Default constructor
    public RentalRequest() {
    }

    // Parameterized constructor
    public RentalRequest(int requestId, int customerId, int equipmentId,
            Timestamp startDatetime, Timestamp endDatetime,
            BigDecimal totalAmount, String requestStatus,
            Timestamp requestDate) {

        this.requestId = requestId;
        this.customerId = customerId;
        this.equipmentId = equipmentId;
        this.startDatetime = startDatetime;
        this.endDatetime = endDatetime;
        this.totalAmount = totalAmount;
        this.requestStatus = requestStatus;
        this.requestDate = requestDate;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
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

    public Timestamp getStartDatetime() {
        return startDatetime;
    }

    public void setStartDatetime(Timestamp startDatetime) {
        this.startDatetime = startDatetime;
    }

    public Timestamp getEndDatetime() {
        return endDatetime;
    }

    public void setEndDatetime(Timestamp endDatetime) {
        this.endDatetime = endDatetime;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getRequestStatus() {
        return requestStatus;
    }

    public void setRequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }

    public Timestamp getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(Timestamp requestDate) {
        this.requestDate = requestDate;
    }
}


package com.rentora.util;

import com.rentora.dao.RentalRequestDAO;
import com.rentora.model.RentalRequest;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

public class TestRentalRequestDAO {

    public static void main(String[] args) {

        RentalRequestDAO requestDAO = new RentalRequestDAO();

        // 1. Create a rental request
        RentalRequest request = new RentalRequest();

        request.setCustomerId(2);
        request.setEquipmentId(1);

        request.setStartDatetime(
                Timestamp.valueOf("2026-12-10 10:00:00"));

        request.setEndDatetime(
                Timestamp.valueOf("2026-12-11 10:00:00"));

        request.setTotalAmount(new BigDecimal("1500.00"));

        int requestId = requestDAO.createRentalRequest(request);

        System.out.println("1. Request creation: "
                + (requestId != -1 ? "Successful. ID: " + requestId
                        : "Failed"));

        if (requestId == -1) {
            return;
        }

        // 2. Retrieve request by ID
        RentalRequest retrieved = requestDAO.getRequestById(requestId);

        System.out.println("2. Retrieve request: "
                + (retrieved != null ? "Successful" : "Failed"));

        // 3. Get customer's requests
        List<RentalRequest> customerRequests = requestDAO.getRequestsByCustomer(2);

        System.out.println("3. Customer request count: "
                + customerRequests.size());

        // 4. Get owner's requests
        List<RentalRequest> ownerRequests = requestDAO.getRequestsByOwner(1);

        System.out.println("4. Owner request count: "
                + ownerRequests.size());

        // 5. Approve request as owner
        boolean approved = requestDAO.updateRequestStatus(
                requestId, 1, "APPROVED");

        System.out.println("5. Request approval: "
                + (approved ? "Successful" : "Failed"));

        // 6. Try cancelling the approved request
        boolean cancelled = requestDAO.cancelRequest(requestId, 2);

        System.out.println("6. Cancellation after approval: "
                + (cancelled ? "Unexpected success"
                        : "Correctly rejected"));

    }
}

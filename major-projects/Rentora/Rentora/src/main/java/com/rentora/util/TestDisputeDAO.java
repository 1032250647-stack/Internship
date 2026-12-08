
package com.rentora.util;

import com.rentora.dao.DisputeDAO;
import com.rentora.model.Dispute;

import java.util.List;

public class TestDisputeDAO {

    public static void main(String[] args) {

        DisputeDAO disputeDAO = new DisputeDAO();

        // Verify these IDs in your database
        int bookingId = 1;
        int reportedBy = 2;

        // 1. Create dispute
        Dispute dispute = new Dispute();

        dispute.setBookingId(bookingId);
        dispute.setReportedBy(reportedBy);
        dispute.setDisputeType("EQUIPMENT_DAMAGE");
        dispute.setDescription(
                "Equipment was returned with visible damage.");
        dispute.setEvidencePhotos(
                "uploads/equipment/damage-evidence.jpg");

        int disputeId = disputeDAO.createDispute(dispute);

        System.out.println("1. Dispute creation: "
                + (disputeId != -1
                        ? "Successful. ID: " + disputeId
                        : "Failed"));

        if (disputeId == -1) {
            return;
        }

        // 2. Retrieve dispute
        Dispute retrieved = disputeDAO.getDisputeById(disputeId);

        System.out.println("2. Retrieve dispute: "
                + (retrieved != null ? "Successful" : "Failed"));

        // 3. Get disputes by user
        List<Dispute> userDisputes = disputeDAO.getDisputesByUser(reportedBy);

        System.out.println("3. User dispute count: "
                + userDisputes.size());

        // 4. Get disputes by booking
        List<Dispute> bookingDisputes = disputeDAO.getDisputesByBooking(bookingId);

        System.out.println("4. Booking dispute count: "
                + bookingDisputes.size());

        // 5. Update dispute status
        boolean updated = disputeDAO.updateDisputeStatus(
                disputeId,
                "UNDER_REVIEW",
                "Admin has started reviewing the evidence.");

        System.out.println("5. Dispute review update: "
                + (updated ? "Successful" : "Failed"));

        // 6. Resolve dispute
        boolean resolved = disputeDAO.updateDisputeStatus(
                disputeId,
                "RESOLVED",
                "Dispute reviewed and resolved.");

        System.out.println("6. Dispute resolution: "
                + (resolved ? "Successful" : "Failed"));

        // 7. Get all disputes
        List<Dispute> allDisputes = disputeDAO.getAllDisputes();

        System.out.println("7. Total disputes: "
                + allDisputes.size());

        // 8. Verify final status
        Dispute finalDispute = disputeDAO.getDisputeById(disputeId);

        System.out.println("8. Final dispute status: "
                + finalDispute.getDisputeStatus());
    }
}

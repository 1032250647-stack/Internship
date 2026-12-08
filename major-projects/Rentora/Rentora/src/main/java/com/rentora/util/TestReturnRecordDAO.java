
package com.rentora.util;

import com.rentora.dao.ReturnRecordDAO;
import com.rentora.model.ReturnRecord;

import java.util.List;

public class TestReturnRecordDAO {

    public static void main(String[] args) {

        ReturnRecordDAO returnDAO = new ReturnRecordDAO();

        // Change this if your booking ID is different
        int bookingId = 1;

        // 1. Create pickup condition record
        ReturnRecord record = new ReturnRecord();

        record.setBookingId(bookingId);
        record.setConditionAtPickup("LIKE_NEW");
        record.setPickupNotes("Equipment checked before handover.");
        record.setPickupPhotos("uploads/equipment/pickup-test.jpg");

        int returnId = returnDAO.createReturnRecord(record);

        System.out.println("1. Pickup record creation: "
                + (returnId != -1
                        ? "Successful. ID: " + returnId
                        : "Failed"));

        if (returnId == -1) {
            return;
        }

        // 2. Retrieve record by ID
        ReturnRecord retrieved = returnDAO.getReturnRecordById(returnId);

        System.out.println("2. Retrieve by ID: "
                + (retrieved != null ? "Successful" : "Failed"));

        // 3. Retrieve record by booking ID
        ReturnRecord bookingRecord = returnDAO.getReturnRecordByBooking(bookingId);

        System.out.println("3. Retrieve by booking: "
                + (bookingRecord != null ? "Successful" : "Failed"));

        // 4. Record equipment return with damage
        boolean returned = returnDAO.recordEquipmentReturn(
                bookingId,
                "FAIR",
                "Minor damage noticed on equipment.",
                "uploads/equipment/return-test.jpg",
                true);

        System.out.println("4. Equipment return recording: "
                + (returned ? "Successful" : "Failed"));

        // 5. Update admin inspection
        boolean inspected = returnDAO.updateInspectionStatus(
                returnId, "DAMAGE_REPORTED");

        System.out.println("5. Admin inspection update: "
                + (inspected ? "Successful" : "Failed"));

        // 6. Verify final record
        ReturnRecord finalRecord = returnDAO.getReturnRecordById(returnId);

        if (finalRecord != null) {
            System.out.println("\n6. FINAL RETURN DETAILS:");
            System.out.println("Pickup condition: "
                    + finalRecord.getConditionAtPickup());
            System.out.println("Return condition: "
                    + finalRecord.getConditionAtReturn());
            System.out.println("Damage reported: "
                    + finalRecord.isDamageReported());
            System.out.println("Inspection status: "
                    + finalRecord.getInspectionStatus());
        }

        // 7. Get all records
        List<ReturnRecord> allRecords = returnDAO.getAllReturnRecords();

        System.out.println("\n7. Total return records: "
                + allRecords.size());
    }
}

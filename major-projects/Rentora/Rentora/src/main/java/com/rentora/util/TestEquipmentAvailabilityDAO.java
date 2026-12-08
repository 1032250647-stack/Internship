
package com.rentora.util;

import com.rentora.dao.EquipmentAvailabilityDAO;
import com.rentora.model.EquipmentAvailability;

import java.sql.Timestamp;
import java.util.List;

public class TestEquipmentAvailabilityDAO {

    public static void main(String[] args) {

        EquipmentAvailabilityDAO availabilityDAO = new EquipmentAvailabilityDAO();

        // Use an existing equipment ID
        int equipmentId = 1;

        Timestamp start = Timestamp.valueOf("2026-12-20 10:00:00");
        Timestamp end = Timestamp.valueOf("2026-12-22 18:00:00");

        // 1. Add blocked availability period
        EquipmentAvailability availability = new EquipmentAvailability();

        availability.setEquipmentId(equipmentId);
        availability.setStartDatetime(start);
        availability.setEndDatetime(end);
        availability.setAvailabilityStatus("BLOCKED");
        availability.setReason("Owner has reserved this equipment.");

        int availabilityId = availabilityDAO.addAvailability(availability);

        System.out.println("1. Availability creation: "
                + (availabilityId != -1
                        ? "Successful. ID: " + availabilityId
                        : "Failed"));

        if (availabilityId == -1) {
            return;
        }

        // 2. Retrieve by ID
        EquipmentAvailability retrieved = availabilityDAO.getAvailabilityById(availabilityId);

        System.out.println("2. Retrieve availability: "
                + (retrieved != null ? "Successful" : "Failed"));

        // 3. Get all equipment availability periods
        List<EquipmentAvailability> records = availabilityDAO.getAvailabilityByEquipment(equipmentId);

        System.out.println("3. Equipment availability count: "
                + records.size());

        // 4. Check overlapping period
        boolean overlappingAvailable = availabilityDAO.isEquipmentAvailable(
                equipmentId,
                Timestamp.valueOf("2026-12-21 12:00:00"),
                Timestamp.valueOf("2026-12-23 12:00:00"));

        System.out.println("4. Overlapping period available: "
                + overlappingAvailable);

        // 5. Check a non-overlapping period
        boolean freePeriod = availabilityDAO.isEquipmentAvailable(
                equipmentId,
                Timestamp.valueOf("2026-12-25 10:00:00"),
                Timestamp.valueOf("2026-12-26 18:00:00"));

        System.out.println("5. Non-overlapping period available: "
                + freePeriod);

        // 6. Update availability period
        retrieved.setAvailabilityStatus("MAINTENANCE");
        retrieved.setReason("Equipment sent for maintenance.");

        boolean updated = availabilityDAO.updateAvailability(retrieved);

        System.out.println("6. Availability update: "
                + (updated ? "Successful" : "Failed"));

        // 7. Delete test record
        boolean deleted = availabilityDAO.deleteAvailability(
                availabilityId, equipmentId);

        System.out.println("7. Test availability deletion: "
                + (deleted ? "Successful" : "Failed"));
    }
}

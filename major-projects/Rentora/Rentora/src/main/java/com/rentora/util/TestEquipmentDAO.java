
package com.rentora.util;

import com.rentora.dao.EquipmentDAO;
import com.rentora.model.Equipment;

import java.math.BigDecimal;
import java.util.List;

public class TestEquipmentDAO {

    public static void main(String[] args) {

        EquipmentDAO dao = new EquipmentDAO();

        // 1. Add equipment
        Equipment equipment = new Equipment();

        equipment.setOwnerId(1);
        equipment.setCategoryId(1);
        equipment.setEquipmentName("Test DSLR Camera");
        equipment.setDescription("Camera for DAO testing");
        equipment.setBrand("Canon");
        equipment.setModel("EOS Test");
        equipment.setConditionStatus("LIKE_NEW");
        equipment.setRentalPrice(new BigDecimal("1200.00"));
        equipment.setPriceUnit("DAY");
        equipment.setSecurityDeposit(new BigDecimal("3000.00"));

        boolean added = dao.addEquipment(equipment);

        if (!added) {
            System.out.println("Equipment addition failed!");
            return;
        }

        int id = equipment.getEquipmentId();

        System.out.println("1. Equipment added. ID: " + id);

        // 2. Retrieve by ID
        Equipment found = dao.getEquipmentById(id);

        System.out.println("2. Retrieved: "
                + (found != null ? found.getEquipmentName() : "Not found"));

        // 3. Retrieve by category
        List<Equipment> categoryList = dao.getEquipmentByCategory(1);

        System.out.println("3. Category equipment count: "
                + categoryList.size());

        // 4. Retrieve by owner
        List<Equipment> ownerList = dao.getEquipmentByOwner(1);

        System.out.println("4. Owner equipment count: "
                + ownerList.size());

        // 5. Search equipment
        List<Equipment> searchList = dao.searchEquipment("Canon");

        System.out.println("5. Search results: "
                + searchList.size());

        // 6. Update equipment
        found.setRentalPrice(new BigDecimal("1500.00"));
        found.setEquipmentName("Updated Test DSLR Camera");

        boolean updated = dao.updateEquipment(found);

        System.out.println("6. Equipment update: "
                + (updated ? "Successful" : "Failed"));

        // 7. Update availability
        boolean availabilityUpdated = dao.updateAvailability(id, 1, "MAINTENANCE");

        System.out.println("7. Availability update: "
                + (availabilityUpdated ? "Successful" : "Failed"));

        // 8. Delete equipment
        boolean deleted = dao.deleteEquipment(id, 1);

        System.out.println("8. Equipment deletion: "
                + (deleted ? "Successful" : "Failed"));
    }
}

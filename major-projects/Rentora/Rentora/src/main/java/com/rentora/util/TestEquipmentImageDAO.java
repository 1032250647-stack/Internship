
package com.rentora.util;

import com.rentora.dao.EquipmentImageDAO;
import com.rentora.model.EquipmentImage;

import java.util.List;

public class TestEquipmentImageDAO {

    public static void main(String[] args) {

        EquipmentImageDAO imageDAO = new EquipmentImageDAO();

        // Use an existing equipment ID
        int equipmentId = 1;

        // 1. Add primary image
        EquipmentImage image1 = new EquipmentImage();

        image1.setEquipmentId(equipmentId);
        image1.setImagePath("uploads/equipment/test-image-1.jpg");
        image1.setPrimary(true);

        int imageId1 = imageDAO.addImage(image1);

        System.out.println("1. Primary image creation: "
                + (imageId1 != -1
                        ? "Successful. ID: " + imageId1
                        : "Failed"));

        if (imageId1 == -1) {
            return;
        }

        // 2. Add another image
        EquipmentImage image2 = new EquipmentImage();

        image2.setEquipmentId(equipmentId);
        image2.setImagePath("uploads/equipment/test-image-2.jpg");
        image2.setPrimary(false);

        int imageId2 = imageDAO.addImage(image2);

        System.out.println("2. Additional image creation: "
                + (imageId2 != -1
                        ? "Successful. ID: " + imageId2
                        : "Failed"));

        if (imageId2 == -1) {
            return;
        }

        // 3. Retrieve image by ID
        EquipmentImage retrieved = imageDAO.getImageById(imageId1);

        System.out.println("3. Retrieve image: "
                + (retrieved != null ? "Successful" : "Failed"));

        // 4. Get all equipment images
        List<EquipmentImage> images = imageDAO.getImagesByEquipment(equipmentId);

        System.out.println("4. Equipment image count: "
                + images.size());

        // 5. Get primary image
        EquipmentImage primary = imageDAO.getPrimaryImage(equipmentId);

        System.out.println("5. Primary image: "
                + (primary != null ? primary.getImagePath() : "Not found"));

        // 6. Change primary image
        boolean changed = imageDAO.setPrimaryImage(imageId2, equipmentId);

        System.out.println("6. Change primary image: "
                + (changed ? "Successful" : "Failed"));

        // 7. Verify new primary image
        EquipmentImage newPrimary = imageDAO.getPrimaryImage(equipmentId);

        System.out.println("7. New primary image ID: "
                + (newPrimary != null ? newPrimary.getImageId() : -1));

        // 8. Delete test images
        boolean deleted1 = imageDAO.deleteImage(imageId1, equipmentId);
        boolean deleted2 = imageDAO.deleteImage(imageId2, equipmentId);

        System.out.println("8. Test image deletion: "
                + (deleted1 && deleted2 ? "Successful" : "Failed"));
    }
}

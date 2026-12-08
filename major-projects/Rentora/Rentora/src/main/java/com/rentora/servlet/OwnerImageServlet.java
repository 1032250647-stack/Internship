package com.rentora.servlet;

import com.rentora.dao.EquipmentDAO;
import com.rentora.dao.EquipmentImageDAO;
import com.rentora.model.Equipment;
import com.rentora.model.EquipmentImage;
import com.rentora.model.User;
import com.rentora.util.UploadUtil;
import com.rentora.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/owner/equipment/images")
@MultipartConfig(maxFileSize = UploadUtil.MAX_IMAGE_BYTES, maxRequestSize = UploadUtil.MAX_IMAGE_BYTES + 1024 * 1024)
public class OwnerImageServlet extends HttpServlet {

    private final EquipmentDAO equipmentDAO = new EquipmentDAO();
    private final EquipmentImageDAO imageDAO = new EquipmentImageDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User owner = (User) request.getSession(false).getAttribute("currentUser");
        Integer equipmentId = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        Equipment eq = equipmentId == null ? null : equipmentDAO.getEquipmentById(equipmentId);

        if (eq == null || eq.getOwnerId() != owner.getUserId()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
            return;
        }

        request.setAttribute("equipment", eq);
        request.setAttribute("images", imageDAO.getImagesByEquipment(equipmentId));
        request.getRequestDispatcher("/WEB-INF/views/owner/equipment-images.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!ValidationUtil.isValidCsrfToken(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid security token.");
            return;
        }
        User owner = (User) request.getSession(false).getAttribute("currentUser");
        Integer equipmentId = ValidationUtil.parsePositiveInt(request.getParameter("equipmentId"));
        Equipment eq = equipmentId == null ? null : equipmentDAO.getEquipmentById(equipmentId);
        if (eq == null || eq.getOwnerId() != owner.getUserId()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
            return;
        }

        String action = ValidationUtil.trimOrNull(request.getParameter("action"));
        String ctx = request.getContextPath();

        if ("setPrimary".equals(action)) {
            Integer imageId = ValidationUtil.parsePositiveInt(request.getParameter("imageId"));
            if (imageId != null && imageDAO.setPrimaryImage(imageId, equipmentId)) {
                response.sendRedirect(ctx + "/owner/equipment/images?id=" + equipmentId + "&success=" + encode("Primary image updated."));
            } else {
                response.sendRedirect(ctx + "/owner/equipment/images?id=" + equipmentId + "&error=" + encode("Could not update primary image."));
            }
            return;
        }

        if ("delete".equals(action)) {
            Integer imageId = ValidationUtil.parsePositiveInt(request.getParameter("imageId"));
            EquipmentImage img = imageId == null ? null : imageDAO.getImageById(imageId);
            if (img != null && img.getEquipmentId() == equipmentId && imageDAO.deleteImage(imageId, equipmentId)) {
                UploadUtil.deleteQuietly(img.getImagePath());
                response.sendRedirect(ctx + "/owner/equipment/images?id=" + equipmentId + "&success=" + encode("Image deleted."));
            } else {
                response.sendRedirect(ctx + "/owner/equipment/images?id=" + equipmentId + "&error=" + encode("Could not delete image."));
            }
            return;
        }

        // Default action: upload new image
        try {
            Part part = request.getPart("imageFile");
            String relativePath = UploadUtil.saveValidatedImage(part, "equipment");
            boolean isPrimary = "true".equals(request.getParameter("isPrimary"))
                    || imageDAO.getImagesByEquipment(equipmentId).isEmpty();

            EquipmentImage img = new EquipmentImage();
            img.setEquipmentId(equipmentId);
            img.setImagePath(relativePath);
            img.setPrimary(isPrimary);

            if (imageDAO.addImage(img) > 0) {
                response.sendRedirect(ctx + "/owner/equipment/images?id=" + equipmentId + "&success=" + encode("Image uploaded securely."));
            } else {
                UploadUtil.deleteQuietly(relativePath);
                response.sendRedirect(ctx + "/owner/equipment/images?id=" + equipmentId + "&error=" + encode("Failed to save image metadata."));
            }
        } catch (Exception e) {
            response.sendRedirect(ctx + "/owner/equipment/images?id=" + equipmentId + "&error=" + encode(e.getMessage()));
        }
    }

    private String encode(String msg) {
        return URLEncoder.encode(msg == null ? "Action failed" : msg, StandardCharsets.UTF_8);
    }
}

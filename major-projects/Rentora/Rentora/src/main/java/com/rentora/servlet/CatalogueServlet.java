package com.rentora.servlet;

import com.rentora.dao.CategoryDAO;
import com.rentora.dao.EquipmentDAO;
import com.rentora.model.Category;
import com.rentora.model.EquipmentView;
import com.rentora.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/equipment")
public class CatalogueServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final EquipmentDAO equipmentDAO = new EquipmentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = ValidationUtil.trimOrNull(request.getParameter("q"));
        Integer categoryId = ValidationUtil.parsePositiveInt(request.getParameter("categoryId"));
        String condition = ValidationUtil.trimOrNull(request.getParameter("condition"));
        String priceUnit = ValidationUtil.trimOrNull(request.getParameter("priceUnit"));
        BigDecimal maxPrice = ValidationUtil.parsePositiveDecimal(request.getParameter("maxPrice"));
        String sortBy = ValidationUtil.trimOrNull(request.getParameter("sortBy"));

        List<Category> categories = categoryDAO.getAllActiveCategories();
        List<EquipmentView> items = equipmentDAO.filterPublicEquipment(
                keyword, categoryId, condition, maxPrice, priceUnit, sortBy);

        request.setAttribute("categories", categories);
        request.setAttribute("equipmentList", items);
        request.setAttribute("q", keyword);
        request.setAttribute("selectedCategoryId", categoryId);
        request.setAttribute("selectedCondition", condition);
        request.setAttribute("selectedPriceUnit", priceUnit);
        request.setAttribute("maxPrice", maxPrice);
        request.setAttribute("sortBy", sortBy);

        request.getRequestDispatcher("/WEB-INF/views/equipment/catalogue.jsp").forward(request, response);
    }
}

package com.rentora.servlet;

import com.rentora.dao.CategoryDAO;
import com.rentora.dao.EquipmentDAO;
import com.rentora.model.Category;
import com.rentora.model.EquipmentView;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final EquipmentDAO equipmentDAO = new EquipmentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Category> categories = categoryDAO.getAllActiveCategories();
        List<EquipmentView> featured = equipmentDAO.filterPublicEquipment(null, null, null, null, null, null);
        if (featured.size() > 8) {
            featured = featured.subList(0, 8);
        }
        request.setAttribute("categories", categories);
        request.setAttribute("featuredEquipment", featured);
        request.getRequestDispatcher("/WEB-INF/views/equipment/home.jsp").forward(request, response);
    }
}

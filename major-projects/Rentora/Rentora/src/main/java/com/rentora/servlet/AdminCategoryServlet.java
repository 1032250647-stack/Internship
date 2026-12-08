package com.rentora.servlet;

import com.rentora.dao.CategoryDAO;
import com.rentora.model.Category;
import com.rentora.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(urlPatterns = {
        "/admin/categories",
        "/admin/category/add",
        "/admin/category/edit",
        "/admin/category/status",
        "/admin/category/delete"
})
public class AdminCategoryServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("categories", categoryDAO.getAllCategories());
        request.getRequestDispatcher("/WEB-INF/views/admin/categories.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        String ctx = request.getContextPath();

        if ("/admin/category/add".equals(path)) {
            String name = ValidationUtil.trimOrNull(request.getParameter("categoryName"));
            String desc = ValidationUtil.trimOrNull(request.getParameter("description"));
            if (ValidationUtil.isBlank(name)) {
                response.sendRedirect(ctx + "/admin/categories?error=" + encode("Category name is required."));
                return;
            }
            Category cat = new Category();
            cat.setCategoryName(name);
            cat.setDescription(desc);
            cat.setStatus("ACTIVE");
            if (categoryDAO.addCategory(cat)) {
                response.sendRedirect(ctx + "/admin/categories?success=" + encode("Category added."));
            } else {
                response.sendRedirect(ctx + "/admin/categories?error=" + encode("Could not add category (name may already exist)."));
            }
            return;
        }

        Integer categoryId = ValidationUtil.parsePositiveInt(request.getParameter("categoryId"));
        if (categoryId == null) {
            response.sendRedirect(ctx + "/admin/categories?error=" + encode("Invalid category ID."));
            return;
        }

        if ("/admin/category/edit".equals(path)) {
            String name = ValidationUtil.trimOrNull(request.getParameter("categoryName"));
            String desc = ValidationUtil.trimOrNull(request.getParameter("description"));
            if (ValidationUtil.isBlank(name)) {
                response.sendRedirect(ctx + "/admin/categories?error=" + encode("Category name is required."));
                return;
            }
            Category cat = new Category();
            cat.setCategoryId(categoryId);
            cat.setCategoryName(name);
            cat.setDescription(desc);
            if (categoryDAO.updateCategory(cat)) {
                response.sendRedirect(ctx + "/admin/categories?success=" + encode("Category updated."));
            } else {
                response.sendRedirect(ctx + "/admin/categories?error=" + encode("Could not update category."));
            }
        } else if ("/admin/category/status".equals(path)) {
            String status = ValidationUtil.trimOrNull(request.getParameter("status"));
            if (categoryDAO.updateCategoryStatus(categoryId, status)) {
                response.sendRedirect(ctx + "/admin/categories?success=" + encode("Category status updated."));
            } else {
                response.sendRedirect(ctx + "/admin/categories?error=" + encode("Invalid category status."));
            }
        } else if ("/admin/category/delete".equals(path)) {
            if (categoryDAO.deleteCategory(categoryId)) {
                response.sendRedirect(ctx + "/admin/categories?success=" + encode("Category deleted."));
            } else {
                response.sendRedirect(ctx + "/admin/categories?error=" + encode("Cannot delete category while equipment listings reference it."));
            }
        }
    }

    private String encode(String msg) {
        return URLEncoder.encode(msg == null ? "Action failed" : msg, StandardCharsets.UTF_8);
    }
}

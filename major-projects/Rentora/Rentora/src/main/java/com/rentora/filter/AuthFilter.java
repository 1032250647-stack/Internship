package com.rentora.filter;

import com.rentora.dao.UserDAO;
import com.rentora.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(urlPatterns = {"/customer/*", "/owner/*", "/admin/*", "/profile"})
public class AuthFilter implements Filter {

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(false);
        User sessionUser = session == null ? null : (User) session.getAttribute("currentUser");
        if (sessionUser == null) {
            response.sendRedirect(request.getContextPath() + "/login?authRequired=1");
            return;
        }

        User freshUser = userDAO.getUserById(sessionUser.getUserId());
        if (freshUser == null || "BLOCKED".equals(freshUser.getAccountStatus())) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login?blocked=1");
            return;
        }
        session.setAttribute("currentUser", freshUser);

        String path = request.getRequestURI().substring(request.getContextPath().length());
        if ("OWNER".equals(freshUser.getRole()) && "PENDING".equals(freshUser.getAccountStatus())) {
            if (!"/owner/pending".equals(path) && !"/profile".equals(path)) {
                response.sendRedirect(request.getContextPath() + "/owner/pending");
                return;
            }
        }

        chain.doFilter(request, response);
    }
}

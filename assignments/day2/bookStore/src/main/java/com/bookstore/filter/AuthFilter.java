
package com.bookstore.filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig config) throws ServletException {
        System.out.println("AuthFilter initialized!");
    }

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
                         throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);

        if (session != null && session.getAttribute("user") != null) {

            resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            resp.setHeader("Pragma", "no-cache");
            resp.setDateHeader("Expires", 0);

            chain.doFilter(request, response);

        } else {

            String loginPage = req.getContextPath() + "/login.html";

            resp.sendRedirect(resp.encodeRedirectURL(loginPage));
        }
    }

    @Override
    public void destroy() {
        System.out.println("AuthFilter destroyed!");
    }
}

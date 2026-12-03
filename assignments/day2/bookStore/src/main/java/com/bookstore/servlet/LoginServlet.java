
package com.bookstore.servlet;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
                          throws ServletException, IOException {

        String user = req.getParameter("username");
        String pass = req.getParameter("password");

        String contextPath = req.getContextPath();

        if ("student".equals(user) && "java123".equals(pass)) {

            HttpSession oldSession = req.getSession(false);

            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = req.getSession(true);

            session.setAttribute("user", user);

            Map<Integer, Integer> cart = new LinkedHashMap<>();

            session.setAttribute("cart", cart);

            Cookie cookie;

            if (req.getParameter("remember") != null) {

                cookie = new Cookie(
                    "savedUser",
                    URLEncoder.encode(user, StandardCharsets.UTF_8)
                );

                cookie.setMaxAge(7 * 24 * 60 * 60);

            } else {

                cookie = new Cookie("savedUser", "");
                cookie.setMaxAge(0);
            }

            cookie.setPath(contextPath + "/");
            resp.addCookie(cookie);

            resp.sendRedirect(
                resp.encodeRedirectURL(contextPath + "/catalog")
            );

        } else {

            resp.sendRedirect(
                resp.encodeRedirectURL(contextPath + "/login.html?error=1")
            );
        }
    }
}


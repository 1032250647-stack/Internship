
package com.example;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/active")
public class ActiveUsersServlet extends HttpServlet {

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Object count = getServletContext().getAttribute("activeUsers");

        resp.setContentType("text/html");

        resp.getWriter().println(
            "Currently Active Users: " + (count == null ? 0 : count)
        );
    }
}


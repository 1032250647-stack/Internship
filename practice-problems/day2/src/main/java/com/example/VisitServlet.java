
package com.example;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/visit")
public class VisitServlet extends HttpServlet {

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();

        Integer count = (Integer) session.getAttribute("count");

        count = (count == null) ? 1 : count + 1;

        session.setAttribute("count", count);

        resp.setContentType("text/html");

        resp.getWriter().println(
            "You have visited " + count + " times in this session"
        );
    }
}

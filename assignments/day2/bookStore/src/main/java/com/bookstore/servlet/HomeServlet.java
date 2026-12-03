
package com.bookstore.servlet;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp) throws IOException {

        AtomicInteger visits = (AtomicInteger)
            getServletContext().getAttribute("visitCount");

        AtomicInteger users = (AtomicInteger)
            getServletContext().getAttribute("activeUsers");

        int count = (visits != null) ? visits.incrementAndGet() : 0;
        int active = (users != null) ? users.get() : 0;

        resp.setContentType("text/html");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().println("<html><body style='font-family:Arial;padding:30px'>");
        resp.getWriter().println("<h1>Welcome to BookStore!</h1>");
        resp.getWriter().println("<h3>Total homepage visits: " + count + "</h3>");
        resp.getWriter().println("<h3>Active sessions: " + active + "</h3>");
        resp.getWriter().println("<a href='" + resp.encodeURL(req.getContextPath()
            + "/login.html") + "'>Login to continue</a>");
        resp.getWriter().println("</body></html>");
    }
}

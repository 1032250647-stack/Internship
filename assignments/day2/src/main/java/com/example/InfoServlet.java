
package com.example;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/info")
public class InfoServlet extends HttpServlet {

    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("text/html");

        PrintWriter out = resp.getWriter();

        out.println("<h1>Request Information</h1>");
        out.println("<p>Method: " + req.getMethod() + "</p>");
        out.println("<p>URI: " + req.getRequestURI() + "</p>");
        out.println("<p>Browser: " + req.getHeader("User-Agent") + "</p>");
        out.println("<p>Client IP: " + req.getRemoteAddr() + "</p>");
        out.println("<p>Name parameter: " + req.getParameter("name") + "</p>");
    }
}

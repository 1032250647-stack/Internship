
package com.example;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/context")
public class ContextServlet extends HttpServlet {

    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("text/html");

        ServletContext ctx = getServletContext();

        String app = ctx.getInitParameter("appName");

        PrintWriter out = resp.getWriter();

        out.println("<h2>Application: " + app + "</h2>");
        out.println("<p>Server: " + ctx.getServerInfo() + "</p>");
        out.println("<p>Real path: " + ctx.getRealPath("/") + "</p>");

        ctx.log("ContextServlet was called");
    }
}

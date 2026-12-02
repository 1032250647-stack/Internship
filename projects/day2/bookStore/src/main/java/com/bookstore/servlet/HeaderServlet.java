
package com.bookstore.servlet;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


public class HeaderServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
                         throws ServletException, IOException {

        resp.setContentType("text/html");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);

        String user = (session != null && session.getAttribute("user") != null)
            ? (String) session.getAttribute("user")
            : "Guest";

        String context = req.getContextPath();

        String catalog = resp.encodeURL(context + "/catalog");
        String cart = resp.encodeURL(context + "/cart");
        String logout = resp.encodeURL(context + "/logout");

        resp.getWriter().println(
            "<div style='background:#55438c;color:white;"
          + "padding:18px;display:flex;justify-content:space-between;"
          + "align-items:center;font-family:Arial;'>"

          + "<h2 style='margin:0;'>BookStore</h2>"

          + "<div>"
          + "Welcome, " + user + " &nbsp; | &nbsp;"

          + "<a style='color:white;' href='" + catalog + "'>Home</a>"
          + " &nbsp; | &nbsp;"

          + "<a style='color:white;' href='" + cart + "'>My Cart</a>"
          + " &nbsp; | &nbsp;"

          + "<a style='color:white;' href='" + logout + "'>Logout</a>"

          + "</div></div><br>"
        );
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
                          throws ServletException, IOException {
        doGet(req, resp);
    }
}



package com.bookstore.servlet;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import com.bookstore.model.Book;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CatalogServlet extends HttpServlet {

    @Override
    public void init() throws ServletException {
        System.out.println("CatalogServlet initialized!");
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
                         throws ServletException, IOException {

        resp.setContentType("text/html");
        resp.setCharacterEncoding("UTF-8");

        String currency = getServletConfig().getInitParameter("currency");
        if (currency == null) {
            currency = "Rs.";
        }

        @SuppressWarnings("unchecked")
        List<Book> books = (List<Book>)
            getServletContext().getAttribute("catalogue");
        if (books == null) {
            books = Collections.emptyList();
        }

        resp.getWriter().println("<html><head>");
        resp.getWriter().println("<title>BookStore Catalogue</title>");

        resp.getWriter().println("<style>");
        resp.getWriter().println(
            "body{font-family:Arial;background:#f4f4f9;padding:30px;}"
          + "table{width:100%;border-collapse:collapse;background:white;}"
          + "th,td{padding:14px;border:1px solid #ddd;text-align:left;}"
          + "th{background:#333;color:white;}"
          + ".btn{background:#6254a4;color:white;padding:8px;"
          + "text-decoration:none;border-radius:5px;}"
        );

        resp.getWriter().println("</style></head><body>");

        // Include common header
        req.getRequestDispatcher("/header").include(req, resp);

        resp.getWriter().println("<h2>Available Books</h2>");
        resp.getWriter().println("<table>");
        resp.getWriter().println(
            "<tr><th>ID</th><th>Title</th><th>Author</th>"
          + "<th>Price</th><th>Action</th></tr>"
        );

        for (Book book : books) {

            String url = resp.encodeURL(
                req.getContextPath() + "/cart?action=add&id="
                + book.getId()
            );

            resp.getWriter().println("<tr>");
            resp.getWriter().println("<td>" + book.getId() + "</td>");
            resp.getWriter().println("<td>" + book.getTitle() + "</td>");
            resp.getWriter().println("<td>" + book.getAuthor() + "</td>");
            resp.getWriter().println(
                "<td>" + currency + " " + book.getPrice() + "</td>"
            );
            resp.getWriter().println(
                "<td><a class='btn' href='" + url + "'>Add to Cart</a></td>"
            );
            resp.getWriter().println("</tr>");
        }

        resp.getWriter().println("</table>");
        resp.getWriter().println("</body></html>");
    }

    @Override
    public void destroy() {
        System.out.println("CatalogServlet destroyed!");
    }
}

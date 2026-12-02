
package com.bookstore.servlet;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import com.bookstore.model.Book;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
                         throws ServletException, IOException {
        resp.sendRedirect(resp.encodeRedirectURL(req.getContextPath() + "/cart"));
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
                          throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect(resp.encodeRedirectURL(req.getContextPath() + "/login.html"));
            return;
        }

        @SuppressWarnings("unchecked")
        Map<Integer, Integer> cart =
            (Map<Integer, Integer>) session.getAttribute("cart");
        if (cart == null) {
            cart = Collections.emptyMap();
        }

        @SuppressWarnings("unchecked")
        List<Book> books = (List<Book>)
            getServletContext().getAttribute("catalogue");
        if (books == null) {
            books = Collections.emptyList();
        }

        resp.setContentType("text/html");
        resp.setCharacterEncoding("UTF-8");

        resp.getWriter().println(
            "<html><head><title>Order Confirmation</title>"
          + "<style>body{font-family:Arial;padding:30px;"
          + "background:#f4f4f9;}table{width:100%;"
          + "border-collapse:collapse;background:white;}"
          + "th,td{padding:12px;border:1px solid #ddd;}"
          + "th{background:#55438c;color:white;}"
          + "</style></head><body>"
        );

        req.getRequestDispatcher("/header").include(req, resp);

        resp.getWriter().println("<h2>Order Confirmation</h2>");

        if (cart.isEmpty()) {
            resp.getWriter().println(
                "<p>Your cart is empty. Please add books first.</p>"
            );
        } else {

            double total = 0;

            resp.getWriter().println(
                "<h3>Thank you for your purchase!</h3>"
            );

            resp.getWriter().println("<table>");
            resp.getWriter().println(
                "<tr><th>Book</th><th>Price</th>"
              + "<th>Quantity</th><th>Subtotal</th></tr>"
            );

            for (Book book : books) {

                int quantity = cart.getOrDefault(book.getId(), 0);

                if (quantity > 0) {

                    double subtotal = book.getPrice() * quantity;
                    total += subtotal;

                    resp.getWriter().println("<tr>");
                    resp.getWriter().println(
                        "<td>" + book.getTitle() + "</td>"
                    );
                    resp.getWriter().println(
                        "<td>Rs. " + book.getPrice() + "</td>"
                    );
                    resp.getWriter().println(
                        "<td>" + quantity + "</td>"
                    );
                    resp.getWriter().println(
                        "<td>Rs. " + subtotal + "</td>"
                    );
                    resp.getWriter().println("</tr>");
                }
            }

            resp.getWriter().println("</table>");
            resp.getWriter().println(
                "<h3>Final Amount: Rs. " + total + "</h3>"
            );

            // Clear cart after successful checkout
            cart.clear();

            resp.getWriter().println(
                "<h3>Your order has been placed successfully!</h3>"
            );
        }

        String catalogUrl = resp.encodeURL(
            req.getContextPath() + "/catalog"
        );

        resp.getWriter().println(
            "<p><a href='" + catalogUrl + "'>Continue Shopping</a></p>"
        );

        resp.getWriter().println("</body></html>");
    }
}

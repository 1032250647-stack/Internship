
package com.bookstore.servlet;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.bookstore.model.Book;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req,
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
            cart = new LinkedHashMap<>();
            session.setAttribute("cart", cart);
        }

        String action = req.getParameter("action");

        // Add book to cart
        if ("add".equals(action)) {

            try {
                int id = Integer.parseInt(req.getParameter("id"));

                @SuppressWarnings("unchecked")
                List<Book> books = (List<Book>)
                    getServletContext().getAttribute("catalogue");
                if (books == null) {
                    books = Collections.emptyList();
                }

                boolean found = false;

                for (Book book : books) {
                    if (book.getId() == id) {
                        cart.put(id, cart.getOrDefault(id, 0) + 1);
                        found = true;
                        break;
                    }
                }

                if (!found) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND,
                                   "Book not found");
                    return;
                }

            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST,
                               "Invalid book ID");
                return;
            }

            resp.sendRedirect(
                resp.encodeRedirectURL(req.getContextPath() + "/cart")
            );
            return;
        }

        // Remove book from cart
        if ("remove".equals(action)) {

            try {
                int id = Integer.parseInt(req.getParameter("id"));
                cart.remove(id);

            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST,
                               "Invalid book ID");
                return;
            }

            resp.sendRedirect(
                resp.encodeRedirectURL(req.getContextPath() + "/cart")
            );
            return;
        }

        // Display cart
        resp.setContentType("text/html");
        resp.setCharacterEncoding("UTF-8");

        @SuppressWarnings("unchecked")
        List<Book> books = (List<Book>)
            getServletContext().getAttribute("catalogue");
        if (books == null) {
            books = Collections.emptyList();
        }

        double total = 0;

        resp.getWriter().println("<html><head><title>My Cart</title>");
        resp.getWriter().println(
            "<style>body{font-family:Arial;padding:25px;background:#f4f4f9;}"
          + "table{width:100%;background:white;border-collapse:collapse;}"
          + "th,td{padding:12px;border:1px solid #ddd;text-align:left;}"
          + "th{background:#55438c;color:white;}"
          + "a{color:#55438c;}</style></head><body>"
        );

        req.getRequestDispatcher("/header").include(req, resp);

        resp.getWriter().println("<h2>My Shopping Cart</h2>");
        resp.getWriter().println("<table>");
        resp.getWriter().println(
            "<tr><th>Book</th><th>Price</th><th>Quantity</th>"
          + "<th>Subtotal</th><th>Action</th></tr>"
        );

        for (Book book : books) {

            int quantity = cart.getOrDefault(book.getId(), 0);

            if (quantity > 0) {

                double subtotal = book.getPrice() * quantity;
                total += subtotal;

                String removeUrl = resp.encodeURL(
                    req.getContextPath() + "/cart?action=remove&id="
                    + book.getId()
                );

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
                resp.getWriter().println(
                    "<td><a href='" + removeUrl + "'>Remove</a></td>"
                );
                resp.getWriter().println("</tr>");
            }
        }

        resp.getWriter().println("</table>");
        resp.getWriter().println("<h3>Total: Rs. " + total + "</h3>");

        if (cart.isEmpty()) {
            resp.getWriter().println("<p>Your cart is empty.</p>");
        } else {
            String checkoutUrl = resp.encodeURL(
                req.getContextPath() + "/checkout"
            );

            resp.getWriter().println(
                "<form action='" + checkoutUrl + "' method='post'>"
              + "<button type='submit'>Checkout</button></form>"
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


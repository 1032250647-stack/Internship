
package com.bookstore.listener;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

import com.bookstore.model.Book;

@WebListener
public class AppListener implements ServletContextListener, HttpSessionListener {

    @Override
    public void contextInitialized(ServletContextEvent e) {

        ServletContext context = e.getServletContext();

        List<Book> books = new ArrayList<>();

        books.add(new Book(1, "Head First Java", "Kathy Sierra", 650));
        books.add(new Book(2, "Effective Java", "Joshua Bloch", 720));
        books.add(new Book(3, "Clean Code", "Robert Martin", 590));
        books.add(new Book(4, "Java: The Complete Reference", "Herbert Schildt", 850));
        books.add(new Book(5, "The Alchemist", "Paulo Coelho", 399));
        books.add(new Book(6, "Atomic Habits", "James Clear", 450));

        context.setAttribute("catalogue", books);

        context.setAttribute("activeUsers", new AtomicInteger(0));
        context.setAttribute("visitCount", new AtomicInteger(0));

        String storeName = context.getInitParameter("storeName");
        System.out.println("Application Name: " + storeName);

        System.out.println("BookStore application started!");
        System.out.println("Book catalogue loaded successfully.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent e) {
        System.out.println("BookStore application stopped!");
    }

    @Override
    public void sessionCreated(HttpSessionEvent e) {

        ServletContext context = e.getSession().getServletContext();

        AtomicInteger count =
            (AtomicInteger) context.getAttribute("activeUsers");

        if (count != null) {
            count.incrementAndGet();
        }
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent e) {

        ServletContext context = e.getSession().getServletContext();

        AtomicInteger count =
            (AtomicInteger) context.getAttribute("activeUsers");

        if (count != null) {
            count.updateAndGet(c -> c > 0 ? c - 1 : 0);
        }
    }
}


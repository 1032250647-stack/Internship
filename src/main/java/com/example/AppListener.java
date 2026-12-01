
package com.example;

import java.util.concurrent.atomic.AtomicInteger;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

@WebListener
public class AppListener implements ServletContextListener, HttpSessionListener {

    private static final AtomicInteger activeUsers = new AtomicInteger();

    @Override
    public void contextInitialized(ServletContextEvent e) {
        e.getServletContext().setAttribute("appStarted", new java.util.Date());
        System.out.println("Application started");
    }

    @Override
    public void contextDestroyed(ServletContextEvent e) {
        System.out.println("Application stopped");
    }

    @Override
    public void sessionCreated(HttpSessionEvent e) {
        int n = activeUsers.incrementAndGet();
        e.getSession().getServletContext().setAttribute("activeUsers", n);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent e) {
        int n = activeUsers.decrementAndGet();
        e.getSession().getServletContext().setAttribute("activeUsers", n);
    }
}



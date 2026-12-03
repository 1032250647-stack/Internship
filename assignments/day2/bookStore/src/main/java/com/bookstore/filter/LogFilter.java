
package com.bookstore.filter;

import java.io.IOException;
import java.time.LocalDateTime;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;


public class LogFilter implements Filter {

    @Override
    public void init(FilterConfig config) throws ServletException {
        System.out.println("LogFilter initialized!");
    }

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
                         throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;

        String method = req.getMethod();
        String url = req.getRequestURI();

        System.out.println("--------------------------------");
        System.out.println("Request Method: " + method);
        System.out.println("Request URL: " + url);
        System.out.println("Request Time: " + LocalDateTime.now());

        chain.doFilter(request, response);

    }

    @Override
    public void destroy() {
        System.out.println("LogFilter destroyed!");
    }
}


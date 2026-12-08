package com.rentora.filter;

import com.rentora.util.ValidationUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Locale;

@WebFilter("/*")
public class EncodingAndCsrfFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (!path.startsWith("/assets/") && !path.startsWith("/media/")) {
            HttpSession session = request.getSession(true);
            ValidationUtil.ensureCsrfToken(session);

            if ("POST".equalsIgnoreCase(request.getMethod())) {
                String contentType = request.getContentType();
                boolean isMultipart = contentType != null
                        && contentType.toLowerCase(Locale.ROOT).startsWith("multipart/form-data");
                // Multipart forms validate CSRF inside their @MultipartConfig servlet after part parsing.
                if (!isMultipart && !ValidationUtil.isValidCsrfToken(request)) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or expired security token. Please refresh and try again.");
                    return;
                }
            }
        }

        chain.doFilter(request, response);
    }
}

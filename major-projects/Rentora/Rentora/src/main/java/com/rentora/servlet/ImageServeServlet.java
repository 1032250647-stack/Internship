package com.rentora.servlet;

import com.rentora.util.UploadUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@WebServlet("/media/*")
public class ImageServeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Path imagePath = UploadUtil.resolveExistingImage(pathInfo.substring(1));
        if (imagePath == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String name = imagePath.getFileName().toString().toLowerCase();
        String mime = "application/octet-stream";
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            mime = "image/jpeg";
        } else if (name.endsWith(".png")) {
            mime = "image/png";
        } else if (name.endsWith(".webp")) {
            mime = "image/webp";
        }

        response.setContentType(mime);
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setContentLengthLong(Files.size(imagePath));
        Files.copy(imagePath, response.getOutputStream());
    }
}

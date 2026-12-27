package com.gpushop.catalog;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public final class HomeServlet extends HttpServlet {
    private final CatalogService catalog = new CatalogService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String brand = request.getParameter("brand");
        String keyword = request.getParameter("q");
        request.setAttribute("products", catalog.find(brand, keyword));
        request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
    }
}

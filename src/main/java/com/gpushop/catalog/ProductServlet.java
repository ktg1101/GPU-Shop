package com.gpushop.catalog;

import com.gpushop.common.error.NotFoundException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

/** Trang chi tiết: /products/{sku}. */
public final class ProductServlet extends HttpServlet {
    public static final String SERVICE = "productDetailService";
    private static final Pattern SKU_PATH = Pattern.compile("/([A-Za-z0-9-]{1,50})");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        var match = SKU_PATH.matcher(path == null ? "" : path);
        if (!match.matches()) {
            throw new NotFoundException("Invalid product path");
        }
        var service = (ProductDetailService) getServletContext().getAttribute(SERVICE);
        try {
            var product = service.findBySku(match.group(1))
                    .orElseThrow(() -> new NotFoundException("Unknown product"));
            request.setAttribute("product", product);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        request.getRequestDispatcher("/WEB-INF/views/product.jsp").forward(request, response);
    }
}

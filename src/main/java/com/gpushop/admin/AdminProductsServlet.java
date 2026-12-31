package com.gpushop.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** Danh sách sản phẩm quản trị. Dữ liệu mẫu tĩnh. */
public final class AdminProductsServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<AdminMockData.Product> products = AdminSupport.isEmptyState(request)
                ? List.of()
                : AdminMockData.PRODUCTS;
        request.setAttribute("products", products);
        AdminSupport.chrome(request, "products");
        AdminSupport.pageHead(request, "GPUSHOP / SẢN PHẨM", "Sản phẩm",
                products.size() + " sản phẩm · Cập nhật " + AdminMockData.clock());
        AdminSupport.notice(request, "Đã tải lại sản phẩm.", "Không thể tải sản phẩm. Vui lòng thử lại.",
                "Dữ liệu vừa được thay đổi. Hãy tải lại trang.");
        request.getRequestDispatcher("/WEB-INF/views/admin/products.jsp").forward(request, response);
    }
}

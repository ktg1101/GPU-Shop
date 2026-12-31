package com.gpushop.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** Tồn kho. Dữ liệu mẫu tĩnh; nút Nhập kho dẫn tới form số lượng. */
public final class AdminInventoryServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<AdminMockData.Stock> stocks = AdminSupport.isEmptyState(request)
                ? List.of()
                : AdminMockData.STOCKS;
        request.setAttribute("stocks", stocks);
        AdminSupport.chrome(request, "inventory");
        AdminSupport.pageHead(request, "GPUSHOP / KHO", "Kho",
                stocks.size() + " SKU · Cập nhật " + AdminMockData.clock());
        AdminSupport.notice(request, "Đã tải lại tồn kho.", "Không thể tải tồn kho. Vui lòng thử lại.",
                "Dữ liệu vừa được thay đổi. Hãy tải lại trang.");
        request.getRequestDispatcher("/WEB-INF/views/admin/inventory.jsp").forward(request, response);
    }
}

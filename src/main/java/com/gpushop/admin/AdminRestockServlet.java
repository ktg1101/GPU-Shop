package com.gpushop.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Form nhập kho cho một SKU. Chưa xử lý POST. */
public final class AdminRestockServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String sku = request.getParameter("sku");
        AdminMockData.Stock stock = sku == null ? null : AdminMockData.findStock(sku).orElse(null);
        if (stock == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String state = request.getParameter("state");
        String quantity = request.getParameter("quantity");
        if (quantity == null) {
            quantity = "error".equals(state) ? "0" : "";
        }
        String quantityError = "";
        if ("error".equals(state)) {
            try {
                int parsed = Integer.parseInt(quantity.trim());
                if (parsed <= 0) {
                    quantityError = "Số lượng phải là số nguyên lớn hơn 0.";
                }
            } catch (NumberFormatException e) {
                quantityError = "Số lượng phải là số nguyên lớn hơn 0.";
            }
        }
        request.setAttribute("stock", stock);
        request.setAttribute("quantity", quantity);
        request.setAttribute("quantityError", quantityError);
        request.setAttribute("formAction", "/admin/inventory/restock");
        request.setAttribute("backUrl", "/admin/inventory");
        AdminSupport.chrome(request, "inventory");
        AdminSupport.pageHead(request, "GPUSHOP / KHO", "Nhập kho",
                stock.sku() + " – " + stock.name());
        AdminSupport.notice(request, "Đã nhập kho.", "Không thể nhập kho. Vui lòng kiểm tra lại.",
                "Dữ liệu vừa được thay đổi. Hãy tải lại trang.");
        request.getRequestDispatcher("/WEB-INF/views/admin/restock.jsp").forward(request, response);
    }
}

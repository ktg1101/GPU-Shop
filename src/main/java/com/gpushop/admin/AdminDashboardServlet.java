package com.gpushop.admin;

import com.gpushop.order.OrderStatus;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;

/** Tổng quan quản trị. Tạm trả dữ liệu mẫu; khi có service sẽ thay bằng dữ liệu thật. */
public final class AdminDashboardServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean empty = AdminSupport.isEmptyState(request);
        List<AdminMockData.Order> pending = empty ? List.of() : AdminMockData.ORDERS.stream()
                .filter(order -> order.status() == OrderStatus.CONFIRMED || order.status() == OrderStatus.PACKING)
                .sorted(Comparator.comparing(AdminMockData.Order::createdAt))
                .limit(10)
                .toList();
        List<AdminMockData.Stock> lowStock = empty ? List.of() : AdminMockData.STOCKS.stream()
                .filter(AdminMockData.Stock::low)
                .sorted(Comparator.comparingInt(AdminMockData.Stock::available))
                .toList();
        List<AdminMockData.Discrepancy> discrepancies = "1".equals(request.getParameter("reconcile"))
                ? AdminMockData.DISCREPANCIES
                : List.of();

        request.setAttribute("pendingOrders", pending);
        request.setAttribute("lowStock", lowStock);
        request.setAttribute("discrepancies", discrepancies);
        request.setAttribute("countConfirmed", count(OrderStatus.CONFIRMED, empty));
        request.setAttribute("countPacking", count(OrderStatus.PACKING, empty));
        request.setAttribute("countShipped", count(OrderStatus.SHIPPED, empty));
        request.setAttribute("countLow", empty ? 0 : AdminMockData.STOCKS.stream().filter(AdminMockData.Stock::low).count());
        request.setAttribute("updatedAt", AdminMockData.clock());
        request.setAttribute("pageTitle", "Tổng quan");
        request.setAttribute("activeNav", "dashboard");
        AdminSupport.notice(request, "Đã tải lại dữ liệu.", "Không thể tải dữ liệu. Vui lòng thử lại.",
                "Dữ liệu vừa được thay đổi. Hãy tải lại trang.");
        request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
    }

    private static long count(OrderStatus status, boolean empty) {
        if (empty) {
            return 0;
        }
        return AdminMockData.ORDERS.stream().filter(order -> order.status() == status).count();
    }
}

package com.gpushop.admin;

import com.gpushop.order.OrderStatus;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;

/** Danh sách đơn hàng có lọc theo trạng thái. Dữ liệu mẫu tĩnh. */
public final class AdminOrdersServlet extends HttpServlet {
    private static final int PAGE_SIZE = 20;
    private static final List<OrderStatus> FILTERABLE = List.of(OrderStatus.CONFIRMED, OrderStatus.PACKING,
            OrderStatus.SHIPPED, OrderStatus.COMPLETED, OrderStatus.CANCELLED, OrderStatus.RETURNED);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String statusParam = request.getParameter("status");
        OrderStatus status = FILTERABLE.stream()
                .filter(candidate -> candidate.name().equals(statusParam))
                .findFirst()
                .orElse(null);
        boolean empty = AdminSupport.isEmptyState(request);

        List<AdminMockData.Order> filtered = empty ? List.of() : AdminMockData.ORDERS.stream()
                .filter(order -> status == null || order.status() == status)
                .sorted(Comparator.comparing(AdminMockData.Order::createdAt).reversed())
                .toList();
        int total = filtered.size();
        int totalPages = Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
        int page = parsePage(request.getParameter("page"), totalPages);
        int from = (page - 1) * PAGE_SIZE;
        int to = Math.min(total, from + PAGE_SIZE);
        String activeStatus = status == null ? "" : status.name();

        request.setAttribute("orders", filtered.subList(from, to));
        request.setAttribute("activeStatus", activeStatus);
        request.setAttribute("page", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalCount", total);
        if (page > 1) {
            request.setAttribute("prevUrl", AdminSupport.ordersUrl(request, activeStatus, page - 1));
        }
        if (page < totalPages) {
            request.setAttribute("nextUrl", AdminSupport.ordersUrl(request, activeStatus, page + 1));
        }
        request.setAttribute("pageTitle", "Đơn hàng");
        request.setAttribute("activeNav", "orders");
        AdminSupport.notice(request, "Đã cập nhật đơn hàng.", "Không thể cập nhật đơn hàng. Vui lòng thử lại.",
                "Đơn vừa được thay đổi. Hãy tải lại trang.");
        request.getRequestDispatcher("/WEB-INF/views/admin/orders.jsp").forward(request, response);
    }

    private static int parsePage(String value, int totalPages) {
        try {
            int page = Integer.parseInt(value);
            return Math.max(1, Math.min(totalPages, page));
        } catch (NumberFormatException | NullPointerException e) {
            return 1;
        }
    }
}

package com.gpushop.admin;

import com.gpushop.order.OrderStatus;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;

/** Hàm dùng chung cho các servlet xem dữ liệu mẫu của khu vực quản trị. */
final class AdminSupport {
    private AdminSupport() {
    }

    static void notice(HttpServletRequest request, String okText, String errorText, String conflictText) {
        String state = request.getParameter("state");
        if ("ok".equals(state)) {
            request.setAttribute("notice", "success");
            request.setAttribute("noticeText", okText);
        } else if ("error".equals(state)) {
            request.setAttribute("notice", "error");
            request.setAttribute("noticeText", errorText);
        } else if ("conflict".equals(state)) {
            request.setAttribute("notice", "error");
            request.setAttribute("noticeText", conflictText);
        }
    }

    static boolean isEmptyState(HttpServletRequest request) {
        return "empty".equals(request.getParameter("state"));
    }

    /** Dựng khung admin (sidebar đếm, người vận hành, ô tìm) cho mọi màn hình. */
    static void chrome(HttpServletRequest request, String activeNav) {
        boolean empty = isEmptyState(request);
        request.setAttribute("activeNav", activeNav);
        request.setAttribute("navOrdersCount", empty ? 0 : AdminMockData.ORDERS.size());
        request.setAttribute("navProductsCount", empty ? 0 : AdminMockData.PRODUCTS.size());
        request.setAttribute("navInventoryCount", empty ? 0 : AdminMockData.STOCKS.size());
        request.setAttribute("navUsersCount", empty ? 0 : AdminMockData.USERS.size());
        request.setAttribute("sideConfirmed", countStatus(OrderStatus.CONFIRMED, empty));
        request.setAttribute("sidePacking", countStatus(OrderStatus.PACKING, empty));
        request.setAttribute("sideShipped", countStatus(OrderStatus.SHIPPED, empty));
        request.setAttribute("sideLow", empty ? 0 : AdminMockData.STOCKS.stream().filter(AdminMockData.Stock::low).count());
        request.setAttribute("operatorName", "Quản trị viên");
        request.setAttribute("operatorEmail", "admin@gpushop.vn");
        request.setAttribute("operatorInitials", "QT");
        request.setAttribute("clockNow", AdminMockData.clock());
        String query = request.getParameter("q");
        request.setAttribute("searchQuery", query == null ? "" : query);
    }

    static void pageHead(HttpServletRequest request, String eyebrow, String title, String subtitle) {
        request.setAttribute("pageEyebrow", eyebrow);
        request.setAttribute("pageTitle", title);
        request.setAttribute("pageSubtitle", subtitle);
    }

    static long countStatus(OrderStatus status, boolean empty) {
        if (empty) {
            return 0;
        }
        return AdminMockData.ORDERS.stream().filter(order -> order.status() == status).count();
    }

    static List<AdminMockData.Order> pendingOrders(boolean empty) {
        if (empty) {
            return List.of();
        }
        return AdminMockData.ORDERS.stream()
                .filter(order -> order.status() == OrderStatus.CONFIRMED || order.status() == OrderStatus.PACKING)
                .sorted(Comparator.comparing(AdminMockData.Order::createdAt))
                .toList();
    }

    static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    /** Đường dẫn hiện tại bỏ context path, dùng làm action cho form xác nhận. */
    static String currentPath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        return uri.startsWith(contextPath) ? uri.substring(contextPath.length()) : uri;
    }

    static String ordersUrl(HttpServletRequest request, String status, int page) {
        StringBuilder url = new StringBuilder(request.getContextPath()).append("/admin/orders?page=").append(page);
        if (status != null && !status.isEmpty()) {
            url.append("&status=").append(status);
        }
        return url.toString();
    }
}

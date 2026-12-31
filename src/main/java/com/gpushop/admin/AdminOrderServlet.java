package com.gpushop.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Chi tiết đơn và trang xác nhận chuyển trạng thái / hủy / hoàn hàng (dữ liệu mẫu). */
public final class AdminOrderServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String[] parts = pathInfo.substring(1).split("/");
        if (parts.length > 2) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        long orderId;
        try {
            orderId = Long.parseLong(parts[0]);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        AdminMockData.Order order = AdminMockData.findOrder(orderId).orElse(null);
        if (order == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        if (parts.length == 1) {
            request.setAttribute("order", order);
            AdminSupport.chrome(request, "orders");
            AdminSupport.pageHead(request, "GPUSHOP / ĐƠN HÀNG", "Đơn #" + order.id(),
                    "Đặt lúc " + order.createdAtText() + " · Cập nhật " + AdminMockData.clock());
            AdminSupport.notice(request, "Đã tải lại đơn hàng.", "Không thể tải đơn hàng. Vui lòng thử lại.",
                    "Đơn vừa được thay đổi. Hãy tải lại trang.");
            request.getRequestDispatcher("/WEB-INF/views/admin/order-detail.jsp").forward(request, response);
            return;
        }

        String action = parts[1];
        boolean allowed = switch (action) {
            case "pack" -> order.canPack();
            case "ship" -> order.canShip();
            case "complete" -> order.canComplete();
            case "cancel" -> order.canCancel();
            case "return" -> order.canReturn();
            default -> false;
        };
        if (!allowed) {
            if (!isKnownAction(action)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            }
            return;
        }

        String target = "Đơn #" + order.id() + " của " + order.customer() + ", tổng " + order.totalText() + ".";
        String title;
        String consequence;
        String button;
        boolean danger;
        switch (action) {
            case "pack" -> {
                title = "Đóng gói đơn #" + order.id();
                consequence = "Đơn sẽ chuyển sang trạng thái Đang đóng gói.";
                button = "Đóng gói";
                danger = false;
            }
            case "ship" -> {
                title = "Giao hàng đơn #" + order.id();
                consequence = "Đơn sẽ chuyển sang trạng thái Đang giao.";
                button = "Giao hàng";
                danger = false;
            }
            case "complete" -> {
                title = "Hoàn tất đơn #" + order.id();
                consequence = "Đơn sẽ chuyển sang trạng thái Hoàn tất.";
                button = "Hoàn tất";
                danger = false;
            }
            case "cancel" -> {
                title = "Hủy đơn #" + order.id();
                consequence = "Số hàng đang giữ sẽ được trả lại kho bán.";
                button = "Hủy đơn";
                danger = true;
            }
            default -> {
                title = "Hoàn hàng đơn #" + order.id();
                consequence = "Số hàng sẽ được nhập lại kho.";
                button = "Hoàn hàng";
                danger = true;
            }
        }
        AdminSupport.chrome(request, "orders");
        AdminSupport.pageHead(request, "GPUSHOP / XÁC NHẬN", title, "Kiểm tra kỹ trước khi thực hiện.");
        request.setAttribute("confirmTarget", target);
        request.setAttribute("confirmConsequence", consequence);
        request.setAttribute("confirmButton", button + " (sắp có)");
        request.setAttribute("confirmButtonClass", danger ? "btn btn-danger" : "btn");
        request.setAttribute("confirmAction", AdminSupport.currentPath(request));
        request.setAttribute("confirmBack", "/admin/orders/" + order.id());
        request.getRequestDispatcher("/WEB-INF/views/admin/confirm.jsp").forward(request, response);
    }

    private static boolean isKnownAction(String action) {
        return switch (action) {
            case "pack", "ship", "complete", "cancel", "return" -> true;
            default -> false;
        };
    }
}

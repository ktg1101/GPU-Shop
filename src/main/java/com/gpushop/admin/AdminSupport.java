package com.gpushop.admin;

import jakarta.servlet.http.HttpServletRequest;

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

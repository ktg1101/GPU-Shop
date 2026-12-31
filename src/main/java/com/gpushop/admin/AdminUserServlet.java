package com.gpushop.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Trang xác nhận khóa / mở khóa tài khoản (dữ liệu mẫu). */
public final class AdminUserServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String[] parts = pathInfo.substring(1).split("/");
        if (parts.length != 2) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        long userId;
        try {
            userId = Long.parseLong(parts[0]);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        AdminMockData.UserRow user = AdminMockData.findUser(userId).orElse(null);
        if (user == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String action = parts[1];
        if (!"lock".equals(action) && !"unlock".equals(action)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        boolean locking = "lock".equals(action);
        if (locking && !user.active() || !locking && user.active()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        String target = "Tài khoản " + user.username() + " (" + user.email() + ").";
        AdminSupport.chrome(request, "users");
        request.setAttribute("confirmTarget", target);
        request.setAttribute("confirmAction", AdminSupport.currentPath(request));
        request.setAttribute("confirmBack", "/admin/users");
        if (locking && user.self()) {
            AdminSupport.pageHead(request, "GPUSHOP / TÀI KHOẢN", "Khóa tài khoản",
                    "Kiểm tra kỹ trước khi thực hiện.");
            request.setAttribute("confirmConsequence", "Tài khoản của chính bạn không thể bị khóa.");
            request.setAttribute("confirmBlocked", "Không thể tự khóa tài khoản của chính mình.");
            request.getRequestDispatcher("/WEB-INF/views/admin/confirm.jsp").forward(request, response);
            return;
        }
        if (locking) {
            AdminSupport.pageHead(request, "GPUSHOP / TÀI KHOẢN", "Khóa tài khoản",
                    "Kiểm tra kỹ trước khi thực hiện.");
            request.setAttribute("confirmConsequence", "Tài khoản sẽ bị khóa và không thể đăng nhập.");
            request.setAttribute("confirmButton", "Khóa tài khoản (sắp có)");
            request.setAttribute("confirmButtonClass", "btn btn-danger");
        } else {
            AdminSupport.pageHead(request, "GPUSHOP / TÀI KHOẢN", "Mở khóa tài khoản",
                    "Kiểm tra kỹ trước khi thực hiện.");
            request.setAttribute("confirmConsequence", "Tài khoản sẽ được mở khóa và có thể đăng nhập lại.");
            request.setAttribute("confirmButton", "Mở khóa (sắp có)");
            request.setAttribute("confirmButtonClass", "btn");
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/confirm.jsp").forward(request, response);
    }
}

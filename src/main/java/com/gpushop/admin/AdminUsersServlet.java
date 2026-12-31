package com.gpushop.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** Danh sách tài khoản. Dữ liệu mẫu tĩnh. */
public final class AdminUsersServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<AdminMockData.UserRow> users = AdminSupport.isEmptyState(request)
                ? List.of()
                : AdminMockData.USERS;
        request.setAttribute("users", users);
        request.setAttribute("pageTitle", "Tài khoản");
        request.setAttribute("activeNav", "users");
        AdminSupport.notice(request, "Đã cập nhật trạng thái tài khoản.",
                "Không thể cập nhật tài khoản. Vui lòng thử lại.",
                "Dữ liệu vừa được thay đổi. Hãy tải lại trang.");
        request.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(request, response);
    }
}

package com.gpushop.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** Sổ kho chỉ đọc. Dữ liệu mẫu tĩnh. */
public final class AdminLedgerServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<AdminMockData.Movement> movements = AdminSupport.isEmptyState(request)
                ? List.of()
                : AdminMockData.MOVEMENTS;
        request.setAttribute("movements", movements);
        AdminSupport.chrome(request, "inventory");
        AdminSupport.pageHead(request, "GPUSHOP / KHO", "Sổ kho",
                "Lịch sử nhập, bán, hoàn, điều chỉnh · Cập nhật " + AdminMockData.clock());
        AdminSupport.notice(request, "Đã tải lại sổ kho.", "Không thể tải sổ kho. Vui lòng thử lại.",
                "Dữ liệu vừa được thay đổi. Hãy tải lại trang.");
        request.getRequestDispatcher("/WEB-INF/views/admin/ledger.jsp").forward(request, response);
    }
}

package com.gpushop.common.web;

import com.gpushop.common.error.ConflictException;
import com.gpushop.common.error.NotFoundException;
import com.gpushop.common.error.ValidationException;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Đích chung của mọi lỗi. Không đưa chi tiết kỹ thuật ra trang. */
public final class ErrorServlet extends HttpServlet {
    private static final Logger LOG = LoggerFactory.getLogger(ErrorServlet.class);

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Throwable error = (Throwable) request.getAttribute(RequestDispatcher.ERROR_EXCEPTION);
        Integer original = (Integer) request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int status = status(error, original == null ? HttpServletResponse.SC_NOT_FOUND : original);
        if (status >= 500) {
            LOG.error("Request failed: requestId={} uri={}", request.getAttribute("requestId"),
                    request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI), error);
        }
        String message = switch (status) {
            case 400 -> error instanceof ValidationException ? error.getMessage() : "Yêu cầu không hợp lệ.";
            case 403 -> "Bạn không có quyền thực hiện thao tác này.";
            case 404 -> "Không tìm thấy trang hoặc dữ liệu.";
            case 409 -> "Dữ liệu vừa được thay đổi. Hãy tải lại trang.";
            case 503 -> "Hệ thống đang bận. Vui lòng thử lại sau ít phút.";
            default -> "Đã có lỗi xảy ra.";
        };
        response.setStatus(status);
        request.setAttribute("status", status);
        request.setAttribute("message", message);
        request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
    }

    private static int status(Throwable error, int fallback) {
        for (Throwable t = error; t != null; t = t.getCause()) {
            if (t instanceof ValidationException) {
                return 400;
            }
            if (t instanceof NotFoundException) {
                return 404;
            }
            if (t instanceof ConflictException) {
                return 409;
            }
            // 08: mất kết nối; 57: bị huỷ hoặc server dừng; transient: hết thời gian chờ pool
            if (t instanceof SQLException sql && (t instanceof java.sql.SQLTransientException
                    || (sql.getSQLState() != null
                    && (sql.getSQLState().startsWith("08") || sql.getSQLState().startsWith("57"))))) {
                return 503;
            }
        }
        return fallback;
    }
}

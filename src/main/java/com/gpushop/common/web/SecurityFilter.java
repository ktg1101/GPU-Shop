package com.gpushop.common.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * UTF-8, header bảo mật, CSRF và phân quyền theo tiền tố URL.
 * Khi đăng nhập, module identity phải gọi changeSessionId() và đặt "userId", "role".
 */
public final class SecurityFilter extends HttpFilter {
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Referrer-Policy", "same-origin");
        response.setHeader("Content-Security-Policy", "default-src 'self'; img-src 'self' https:; "
                + "form-action 'self'; frame-ancestors 'none'; base-uri 'self'");

        String path = request.getServletPath() + (request.getPathInfo() == null ? "" : request.getPathInfo());
        // File tĩnh: không tạo session; bắt trình duyệt kiểm tra lại (ETag) để không dùng CSS cũ
        if (path.equals("/health") || path.equals("/ready") || under(path, "/assets")) {
            if (under(path, "/assets")) {
                response.setHeader("Cache-Control", "no-cache");
            }
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession();
        String token = (String) session.getAttribute("csrfToken");
        if (token == null) {
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute("csrfToken", token);
        }

        String method = request.getMethod();
        boolean safe = method.equals("GET") || method.equals("HEAD") || method.equals("OPTIONS");
        // Callback thanh toán sau này phải được miễn CSRF và tự kiểm tra chữ ký.
        if (!safe && !matches(token, request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        boolean adminArea = under(path, "/admin");
        if (adminArea || under(path, "/account")) {
            if (session.getAttribute("userId") == null) {
                // Tạm thời: giao diện /admin/* đang dựng với dữ liệu mẫu, chưa có đăng nhập.
                // Chỉ cho GET đi qua để xem thiết kế; bỏ nhánh này khi nối xong IdentityService/LoginServlet.
                if (adminArea && (method.equals("GET") || method.equals("HEAD"))) {
                    chain.doFilter(request, response);
                    return;
                }
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            if (adminArea && !"ADMIN".equals(session.getAttribute("role"))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private static boolean under(String path, String prefix) {
        return path.equals(prefix) || path.startsWith(prefix + "/");
    }

    private static boolean matches(String expected, String actual) {
        return actual != null && MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
    }
}

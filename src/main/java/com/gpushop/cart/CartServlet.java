package com.gpushop.cart;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/** Trang giỏ hàng. Tạm trả dữ liệu mẫu; khi có CartService, thay bằng giỏ thật của người dùng. */
public final class CartServlet extends HttpServlet {
    private static final CartService.CartView SAMPLE = sample();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("cart", SAMPLE);
        request.getRequestDispatcher("/WEB-INF/views/cart.jsp").forward(request, response);
    }

    private static CartService.CartView sample() {
        List<CartService.CartViewLine> lines = List.of(
                new CartService.CartViewLine(1, "NV-5070TI", "GeForce RTX 5070 Ti",
                        BigDecimal.valueOf(24_490_000), 1),
                new CartService.CartViewLine(2, "AMD-9070XT", "Radeon RX 9070 XT",
                        BigDecimal.valueOf(18_990_000), 2));
        BigDecimal total = lines.stream()
                .map(line -> line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartService.CartView(lines, total);
    }
}

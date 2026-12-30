<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:url var="home" value="/"/>
<c:url var="cartUrl" value="/cart"/>
<c:set var="lines" value="${cart.lines()}"/>
<c:set var="count" value="${lines.size()}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Giỏ hàng – GPUShop</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/home.css?v=2'/>">
</head>
<body>
<%@ include file="header.jspf" %>

<main class="wrap">
  <nav class="crumbs" aria-label="Đường dẫn">
    <a href="${home}">Trang chủ</a> /
    <span>Giỏ hàng</span>
  </nav>

  <div class="cart-head">
    <h1>Giỏ hàng</h1>
    <c:if test="${not empty lines}">
      <span class="meta">${count} mặt hàng</span>
    </c:if>
  </div>
  <p class="note">Dữ liệu mẫu để thiết kế giao diện; thao tác giỏ hàng sẽ hoạt động khi nối xong phần nghiệp vụ.</p>

  <c:choose>
    <c:when test="${empty lines}">
      <p class="empty">Giỏ hàng đang trống.
        <a href="${home}#san-pham">Xem sản phẩm</a>
      </p>
    </c:when>
    <c:otherwise>
      <div class="cart-layout">
        <section class="cart-list" aria-label="Sản phẩm trong giỏ">
          <c:forEach var="line" items="${lines}">
            <article class="cart-line">
              <a class="cart-thumb" href="<c:url value='/products/${line.sku()}'/>" aria-hidden="true" tabindex="-1">
                <div class="gpu small"><i></i><i></i></div>
              </a>
              <div class="cart-info">
                <h2><a href="<c:url value='/products/${line.sku()}'/>"><c:out value="${line.name()}"/></a></h2>
                <p class="meta">Mã: <c:out value="${line.sku()}"/> · Đơn giá: <span class="nowrap"><fmt:formatNumber value="${line.unitPrice()}" maxFractionDigits="0"/> ₫</span></p>
                <div class="qty" role="group" aria-label="Số lượng">
                  <button type="button" disabled aria-label="Giảm số lượng">−</button>
                  <output aria-label="Số lượng">${line.quantity()}</output>
                  <button type="button" disabled aria-label="Tăng số lượng">+</button>
                </div>
              </div>
              <div class="cart-line-price">
                <p class="price"><fmt:formatNumber value="${line.unitPrice() * line.quantity()}" maxFractionDigits="0"/> ₫</p>
                <a class="link-danger" href="${cartUrl}">Xóa</a>
              </div>
            </article>
          </c:forEach>
        </section>

        <aside class="summary" aria-label="Tóm tắt đơn hàng">
          <h2>Tóm tắt đơn</h2>
          <dl class="summary-rows">
            <div><dt>Tạm tính (${count} mặt hàng)</dt>
              <dd><fmt:formatNumber value="${cart.total()}" maxFractionDigits="0"/> ₫</dd></div>
            <div><dt>Phí vận chuyển</dt><dd>Miễn phí</dd></div>
            <div class="summary-total"><dt>Tổng cộng</dt>
              <dd><fmt:formatNumber value="${cart.total()}" maxFractionDigits="0"/> ₫</dd></div>
          </dl>
          <button type="button" class="checkout" disabled>Tiến hành thanh toán (sắp có)</button>
          <a class="btn ghost" href="${home}#san-pham">Tiếp tục mua hàng</a>
          <p class="note">Thanh toán khi nhận hàng (COD) – sắp có.</p>
        </aside>
      </div>
    </c:otherwise>
  </c:choose>
</main>

<footer><div class="wrap">GPUShop · Dự án học tập</div></footer>
</body>
</html>

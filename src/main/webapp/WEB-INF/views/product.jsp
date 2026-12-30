<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:url var="home" value="/"/>
<c:set var="s" value="${product.summary()}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:out value="${s.name()}"/> – GPUShop</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/home.css?v=3'/>">
</head>
<body>
<%@ include file="header.jspf" %>

<main class="wrap">
  <nav class="crumbs" aria-label="Đường dẫn">
    <a href="${home}">Trang chủ</a> /
    <a href="${home}?brand=<c:out value='${s.vendor()}'/>#san-pham"><c:out value="${s.vendor()}"/></a> /
    <span><c:out value="${s.name()}"/></span>
  </nav>

  <section class="product ${s.vendor() == 'AMD' ? 'amd' : 'nvidia'}">
    <div class="product-media"><div class="gpu" aria-hidden="true"><i></i><i></i><i></i></div></div>

    <div class="product-info">
      <span class="tag"><c:out value="${s.vendor()}"/></span>
      <h1><c:out value="${s.name()}"/></h1>
      <p class="meta">Hãng: <c:out value="${product.brand()}"/> · Mã: <c:out value="${s.sku()}"/></p>
      <p class="price big"><fmt:formatNumber value="${s.price()}" maxFractionDigits="0"/> ₫</p>
      <c:choose>
        <c:when test="${product.available() > 0}">
          <p class="stock in">Còn hàng (${product.available()} chiếc)</p>
        </c:when>
        <c:otherwise><p class="stock out">Tạm hết hàng</p></c:otherwise>
      </c:choose>
      <c:choose>
        <c:when test="${product.available() > 0}">
          <a class="buy" href="<c:url value='/cart'/>">Thêm vào giỏ</a>
        </c:when>
        <c:otherwise>
          <button type="button" class="buy" disabled>Tạm hết hàng</button>
        </c:otherwise>
      </c:choose>
      <ul class="perks">
        <li>Bảo hành ${product.warrantyMonths()} tháng</li>
        <li>Thanh toán khi nhận hàng (COD) – sắp có</li>
      </ul>
    </div>
  </section>

  <section class="details">
    <div>
      <h2>Thông số kỹ thuật</h2>
      <table class="specs">
        <tr><th scope="row">Chip đồ hoạ</th><td><c:out value="${product.chip()}"/></td></tr>
        <tr><th scope="row">Bộ nhớ</th><td>${s.vramGb()} GB <c:out value="${s.memoryType()}"/></td></tr>
        <tr><th scope="row">Công suất (TDP)</th><td>${s.tdpW()} W</td></tr>
        <tr><th scope="row">Nguồn tối thiểu</th><td>${product.psuMinW()} W</td></tr>
        <tr><th scope="row">Chiều dài</th><td>${product.lengthMm()} mm</td></tr>
        <tr><th scope="row">Độ dày</th><td><fmt:formatNumber value="${product.slotWidth()}"/> khe</td></tr>
      </table>
    </div>
    <aside class="checklist">
      <h2>Kiểm tra trước khi mua</h2>
      <ul>
        <li>Nguồn máy tính từ <strong>${product.psuMinW()} W</strong> trở lên.</li>
        <li>Thùng máy còn chỗ cho card dài <strong>${product.lengthMm()} mm</strong>.</li>
        <li>Đủ khe trống cho card dày <strong><fmt:formatNumber value="${product.slotWidth()}"/> khe</strong>.</li>
      </ul>
    </aside>
  </section>
</main>

<footer><div class="wrap">GPUShop · Dự án học tập</div></footer>
</body>
</html>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:url var="home" value="/"/>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>GPUShop – Card đồ hoạ NVIDIA và AMD</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/home.css'/>">
</head>
<body>
<header class="topbar">
  <div class="wrap">
    <a class="logo" href="${home}">GPU<span>Shop</span></a>
    <form class="search" action="${home}#san-pham" method="get" role="search">
      <input type="search" name="q" maxlength="100" value="<c:out value='${param.q}'/>"
             placeholder="Tìm card: 5070, 9070 XT…" aria-label="Tìm sản phẩm">
      <button type="submit">Tìm</button>
    </form>
    <nav aria-label="Tài khoản">
      <span class="soon" title="Sắp có">Đăng nhập</span>
      <span class="soon" title="Sắp có">Giỏ hàng</span>
    </nav>
  </div>
</header>

<main>
  <section class="hero">
    <div class="wrap">
      <div>
        <h1>Chọn đúng card cho cỗ máy của bạn</h1>
        <p>Card đồ hoạ NVIDIA GeForce và AMD Radeon. So sánh VRAM, công suất và giá ngay trên một trang.</p>
        <a class="btn" href="#san-pham">Xem sản phẩm</a>
      </div>
      <div class="gpu" aria-hidden="true"><i></i><i></i><i></i></div>
    </div>
  </section>

  <section class="wrap brands" aria-label="Chọn hãng">
    <a class="brand nvidia" href="${home}?brand=NVIDIA#san-pham"><strong>NVIDIA</strong><span>Dòng GeForce RTX</span></a>
    <a class="brand amd" href="${home}?brand=AMD#san-pham"><strong>AMD</strong><span>Dòng Radeon RX</span></a>
  </section>

  <section class="wrap" id="san-pham">
    <div class="section-head">
      <h2>Sản phẩm nổi bật</h2>
      <div class="filters">
        <a href="${home}#san-pham" class="${empty param.brand ? 'on' : ''}">Tất cả</a>
        <a href="${home}?brand=NVIDIA#san-pham" class="${param.brand == 'NVIDIA' ? 'on' : ''}">NVIDIA</a>
        <a href="${home}?brand=AMD#san-pham" class="${param.brand == 'AMD' ? 'on' : ''}">AMD</a>
      </div>
    </div>
    <p class="note">Giá và danh sách là dữ liệu mẫu để thiết kế giao diện.</p>

    <c:choose>
      <c:when test="${empty products}">
        <p class="empty">Không tìm thấy sản phẩm phù hợp. <a href="${home}#san-pham">Xem tất cả</a></p>
      </c:when>
      <c:otherwise>
        <ul class="grid">
          <c:forEach var="p" items="${products}">
            <li class="card ${p.brand == 'AMD' ? 'amd' : 'nvidia'}">
              <div class="thumb"><div class="gpu small" aria-hidden="true"><i></i><i></i></div></div>
              <span class="tag"><c:out value="${p.brand}"/></span>
              <h3><c:out value="${p.name}"/></h3>
              <dl>
                <div><dt>VRAM</dt><dd>${p.vramGb} GB <c:out value="${p.memoryType}"/></dd></div>
                <div><dt>Công suất</dt><dd>${p.powerWatt} W</dd></div>
              </dl>
              <p class="price"><fmt:formatNumber value="${p.price}" maxFractionDigits="0"/> ₫</p>
              <button type="button" disabled>Thêm vào giỏ (sắp có)</button>
            </li>
          </c:forEach>
        </ul>
      </c:otherwise>
    </c:choose>
  </section>

  <section class="wrap guide">
    <h2>Chọn theo nhu cầu</h2>
    <div>
      <article><h3>Chơi game 1080p – 1440p</h3><p>Ưu tiên card từ 12 GB VRAM, công suất vừa phải để dễ nâng cấp.</p></article>
      <article><h3>Game 4K</h3><p>Chọn card từ 16 GB VRAM và kiểm tra nguồn máy tính trước khi mua.</p></article>
      <article><h3>Đồ hoạ và AI</h3><p>VRAM càng lớn càng xử lý được dự án và mô hình nặng hơn.</p></article>
    </div>
  </section>
</main>

<footer><div class="wrap">GPUShop · Dự án học tập</div></footer>
</body>
</html>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:url var="home" value="/"/>
<c:url var="loginUrl" value="/login"/>
<c:url var="registerUrl" value="/register"/>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Đăng ký – GPUShop</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/home.css?v=3'/>">
</head>
<body>
<%@ include file="header.jspf" %>

<main class="wrap">
  <section class="auth">
    <h1>Tạo tài khoản</h1>
    <p class="note">Dữ liệu mẫu để thiết kế giao diện; chức năng đăng ký sẽ hoạt động khi nối xong phần nghiệp vụ.</p>

    <form action="${registerUrl}" method="post" novalidate>
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">

      <div class="field">
        <label for="username">Tên đăng nhập</label>
        <input id="username" name="username" type="text" maxlength="50" autocomplete="username"
               autocapitalize="none" spellcheck="false" required>
        <p class="hint">Tối đa 50 ký tự, không dấu.</p>
      </div>

      <div class="field">
        <label for="email">Email</label>
        <input id="email" name="email" type="email" maxlength="254" autocomplete="email"
               inputmode="email" required>
      </div>

      <div class="field">
        <label for="password">Mật khẩu</label>
        <input id="password" name="password" type="password" maxlength="100"
               autocomplete="new-password" required>
        <p class="hint">Tối thiểu 8 ký tự.</p>
      </div>

      <div class="field">
        <label for="confirmPassword">Nhập lại mật khẩu</label>
        <input id="confirmPassword" name="confirmPassword" type="password" maxlength="100"
               autocomplete="new-password" required>
      </div>

      <button type="submit" class="btn" disabled>Đăng ký (sắp có)</button>
    </form>

    <p class="auth-alt">Đã có tài khoản? <a href="${loginUrl}">Đăng nhập</a></p>
  </section>
</main>

<footer><div class="wrap">GPUShop · Dự án học tập</div></footer>
</body>
</html>

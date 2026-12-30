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
  <title>Đăng nhập – GPUShop</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/home.css?v=3'/>">
</head>
<body>
<%@ include file="header.jspf" %>

<main class="wrap">
  <section class="auth">
    <h1>Đăng nhập</h1>
    <p class="note">Dữ liệu mẫu để thiết kế giao diện; chức năng đăng nhập sẽ hoạt động khi nối xong phần nghiệp vụ.</p>

    <form action="${loginUrl}" method="post" novalidate>
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">

      <div class="field">
        <label for="login">Tên đăng nhập hoặc email</label>
        <input id="login" name="login" type="text" maxlength="254" autocomplete="username"
               autocapitalize="none" spellcheck="false" required>
      </div>

      <div class="field">
        <label for="password">Mật khẩu</label>
        <input id="password" name="password" type="password" maxlength="100"
               autocomplete="current-password" required>
      </div>

      <button type="submit" class="btn" disabled>Đăng nhập (sắp có)</button>
    </form>

    <p class="auth-alt">Chưa có tài khoản? <a href="${registerUrl}">Đăng ký</a></p>
  </section>
</main>

<footer><div class="wrap">GPUShop · Dự án học tập</div></footer>
</body>
</html>

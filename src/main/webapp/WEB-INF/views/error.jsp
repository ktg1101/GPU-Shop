<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>GPUShop – Lỗi ${status}</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/home.css?v=3'/>">
</head>
<body>
<main class="wrap">
  <h1>Lỗi ${status}</h1>
  <p><c:out value="${message}"/></p>
  <p>Mã yêu cầu: <c:out value="${requestId}"/></p>
  <p><a class="btn" href="<c:url value='/'/>">Về trang chủ</a></p>
</main>
</body>
</html>

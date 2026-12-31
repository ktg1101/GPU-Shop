<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ include file="head.jspf" %>

    <header class="page-top">
      <div class="page-heading">
        <p class="eyebrow"><c:out value="${pageEyebrow}"/></p>
        <h1><c:out value="${pageTitle}"/></h1>
        <p class="page-sub"><c:out value="${pageSubtitle}"/></p>
      </div>
    </header>

    <%@ include file="notices.jspf" %>

    <p class="note">Dữ liệu mẫu; nhập kho sẽ hoạt động khi nối xong phần nghiệp vụ.</p>

    <form action="<c:url value='${formAction}'/>" method="post" class="form-card" novalidate>
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
      <input type="hidden" name="sku" value="<c:out value='${stock.sku()}'/>">

      <p class="confirm-target"><c:out value="${stock.sku()}"/> – <c:out value="${stock.name()}"/></p>
      <p class="note">Tồn thực: <c:out value="${stock.onHand()}"/> · Đang giữ: <c:out value="${stock.reserved()}"/> · Còn bán được: <c:out value="${stock.available()}"/></p>

      <div class="field">
        <label for="quantity">Số lượng</label>
        <input id="quantity" name="quantity" type="number" min="1" step="1" inputmode="numeric"
               value="<c:out value='${quantity}'/>" aria-invalid="${not empty quantityError}" aria-describedby="quantity-error">
        <p class="field-error" id="quantity-error"><c:out value="${quantityError}"/></p>
      </div>

      <div class="form-actions">
        <button type="submit" class="btn" disabled>Nhập kho (sắp có)</button>
        <a class="btn btn-secondary" href="<c:url value='${backUrl}'/>">Quay lại</a>
      </div>
    </form>

<%@ include file="foot.jspf" %>

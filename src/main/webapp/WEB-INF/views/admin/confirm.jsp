<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ include file="head.jspf" %>

    <div class="page-head">
      <h1 class="page-title"><c:out value="${pageTitle}"/></h1>
    </div>

    <p class="note">Dữ liệu mẫu để thiết kế giao diện; thao tác sẽ hoạt động khi nối xong phần nghiệp vụ.</p>
    <%@ include file="notices.jspf" %>

    <section class="confirm-card">
      <p class="confirm-target"><c:out value="${confirmTarget}"/></p>
      <p class="confirm-consequence"><c:out value="${confirmConsequence}"/></p>

      <form action="<c:url value='${confirmAction}'/>" method="post" class="confirm-actions">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
        <c:if test="${empty confirmBlocked}">
          <button type="submit" class="${confirmButtonClass}" disabled><c:out value="${confirmButton}"/></button>
        </c:if>
        <a class="btn btn-secondary" href="<c:url value='${confirmBack}'/>">Quay lại</a>
      </form>

      <c:if test="${not empty confirmBlocked}">
        <p class="notice notice-error confirm-blocked" role="alert"><c:out value="${confirmBlocked}"/></p>
      </c:if>
    </section>

<%@ include file="foot.jspf" %>

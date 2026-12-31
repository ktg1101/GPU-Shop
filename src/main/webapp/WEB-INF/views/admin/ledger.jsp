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

    <p class="note">Dữ liệu mẫu; sổ kho chỉ đọc và sẽ nối với nghiệp vụ sau.</p>

    <nav class="tabs" aria-label="Kho">
      <a href="<c:url value='/admin/inventory'/>" aria-current="false">Tồn kho</a>
      <a href="<c:url value='/admin/inventory/ledger'/>" aria-current="page">Sổ kho</a>
    </nav>

    <section class="card">
      <c:choose>
        <c:when test="${empty movements}">
          <p class="empty">Không có bản ghi sổ kho.</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table class="table">
              <thead>
                <tr>
                  <th>Thời gian</th>
                  <th>Loại</th>
                  <th class="num">Thay đổi</th>
                  <th>Mã đơn</th>
                  <th>Người thực hiện</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="movement" items="${movements}">
                  <tr>
                    <td data-label="Thời gian" class="nowrap"><c:out value="${movement.at()}"/></td>
                    <td data-label="Loại"><c:out value="${movement.type()}"/></td>
                    <td data-label="Thay đổi" class="num"><c:out value="${movement.deltaText()}"/></td>
                    <td data-label="Mã đơn" class="order-code">
                      <c:choose>
                        <c:when test="${not empty movement.orderId()}">
                          <a href="<c:url value='/admin/orders/${movement.orderId()}'/>">#<c:out value="${movement.orderId()}"/></a>
                        </c:when>
                        <c:otherwise><span class="meta">—</span></c:otherwise>
                      </c:choose>
                    </td>
                    <td data-label="Người thực hiện"><c:out value="${movement.by()}"/></td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </c:otherwise>
      </c:choose>
    </section>

<%@ include file="foot.jspf" %>

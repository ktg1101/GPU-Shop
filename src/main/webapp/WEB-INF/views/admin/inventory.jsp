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

    <nav class="tabs" aria-label="Kho">
      <a href="<c:url value='/admin/inventory'/>" aria-current="page">Tồn kho</a>
      <a href="<c:url value='/admin/inventory/ledger'/>" aria-current="false">Sổ kho</a>
    </nav>

    <section class="card">
      <c:choose>
        <c:when test="${empty stocks}">
          <p class="empty">Không có dữ liệu tồn kho.</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table class="table table-inventory">
              <thead>
                <tr>
                  <th>SKU</th>
                  <th>Tên</th>
                  <th class="num">Tồn thực</th>
                  <th class="num">Đang giữ</th>
                  <th class="num">Còn bán được</th>
                  <th>Nhập kho</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="stock" items="${stocks}">
                  <c:url var="restockUrl" value="/admin/inventory/restock"><c:param name="sku" value="${stock.sku()}"/></c:url>
                  <tr>
                    <td data-label="SKU"><c:out value="${stock.sku()}"/></td>
                    <td data-label="Tên"><span class="brand-name ${stock.markClass()}"><c:out value="${stock.name()}"/></span></td>
                    <td data-label="Tồn thực" class="num"><c:out value="${stock.onHand()}"/></td>
                    <td data-label="Đang giữ" class="num"><c:out value="${stock.reserved()}"/></td>
                    <td data-label="Còn bán được" class="num"><c:out value="${stock.available()}"/></td>
                    <td data-label="Nhập kho"><a class="btn gho btn-sm" href="${restockUrl}">Nhập kho</a></td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </c:otherwise>
      </c:choose>
    </section>

<%@ include file="foot.jspf" %>

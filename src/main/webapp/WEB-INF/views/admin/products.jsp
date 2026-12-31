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
      <div class="page-actions">
        <a class="btn pri" href="<c:url value='/admin/products/new'/>">Thêm sản phẩm</a>
      </div>
    </header>

    <%@ include file="notices.jspf" %>

    <p class="note">Dữ liệu mẫu; thao tác sẽ hoạt động khi nối xong phần nghiệp vụ.</p>

    <section class="card">
      <c:choose>
        <c:when test="${empty products}">
          <p class="empty">Không có sản phẩm.</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table class="table">
              <thead>
                <tr>
                  <th>SKU</th>
                  <th>Tên</th>
                  <th class="num">Giá</th>
                  <th>Trạng thái</th>
                  <th class="actions">Thao tác</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="product" items="${products}">
                  <tr>
                    <td data-label="SKU"><c:out value="${product.sku()}"/></td>
                    <td data-label="Tên"><span class="brand-name ${product.markClass()}"><c:out value="${product.name()}"/></span></td>
                    <td data-label="Giá" class="num"><fmt:formatNumber value="${product.price()}" maxFractionDigits="0"/> ₫</td>
                    <td data-label="Trạng thái"><span class="badge badge-${product.statusTone()}"><c:out value="${product.statusLabel()}"/></span></td>
                    <td data-label="Thao tác" class="actions">
                      <div class="row-actions">
                        <a class="link-action" href="<c:url value='/admin/products/${product.sku()}/edit'/>">Sửa</a>
                        <c:if test="${product.active()}">
                          <a class="link-action link-danger" href="<c:url value='/admin/products/${product.sku()}/deactivate'/>">Ngừng bán</a>
                        </c:if>
                      </div>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </c:otherwise>
      </c:choose>
    </section>

<%@ include file="foot.jspf" %>

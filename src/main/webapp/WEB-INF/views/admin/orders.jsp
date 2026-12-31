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

    <p class="note">Dữ liệu mẫu; thao tác sẽ hoạt động khi nối xong phần nghiệp vụ.</p>

    <c:url var="allUrl" value="/admin/orders"/>
    <c:url var="confirmedUrl" value="/admin/orders"><c:param name="status" value="CONFIRMED"/></c:url>
    <c:url var="packingUrl" value="/admin/orders"><c:param name="status" value="PACKING"/></c:url>
    <c:url var="shippedUrl" value="/admin/orders"><c:param name="status" value="SHIPPED"/></c:url>
    <c:url var="completedUrl" value="/admin/orders"><c:param name="status" value="COMPLETED"/></c:url>
    <c:url var="cancelledUrl" value="/admin/orders"><c:param name="status" value="CANCELLED"/></c:url>
    <c:url var="returnedUrl" value="/admin/orders"><c:param name="status" value="RETURNED"/></c:url>

    <nav class="tabs" aria-label="Lọc theo trạng thái">
      <a href="${allUrl}" aria-current="${empty activeStatus ? 'page' : 'false'}">Tất cả</a>
      <a href="${confirmedUrl}" aria-current="${activeStatus == 'CONFIRMED' ? 'page' : 'false'}">Chờ đóng gói</a>
      <a href="${packingUrl}" aria-current="${activeStatus == 'PACKING' ? 'page' : 'false'}">Đang đóng gói</a>
      <a href="${shippedUrl}" aria-current="${activeStatus == 'SHIPPED' ? 'page' : 'false'}">Đang giao</a>
      <a href="${completedUrl}" aria-current="${activeStatus == 'COMPLETED' ? 'page' : 'false'}">Hoàn tất</a>
      <a href="${cancelledUrl}" aria-current="${activeStatus == 'CANCELLED' ? 'page' : 'false'}">Đã hủy</a>
      <a href="${returnedUrl}" aria-current="${activeStatus == 'RETURNED' ? 'page' : 'false'}">Đã hoàn hàng</a>
    </nav>

    <section class="card">
      <c:choose>
        <c:when test="${empty orders}">
          <p class="empty">Không có đơn hàng.</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table class="table">
              <thead>
                <tr>
                  <th>Mã</th>
                  <th>Khách</th>
                  <th class="num">Tổng</th>
                  <th>Ngày đặt</th>
                  <th>Trạng thái</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="order" items="${orders}">
                  <tr>
                    <td data-label="Mã" class="order-code"><a href="<c:url value='/admin/orders/${order.id()}'/>">#<c:out value="${order.id()}"/></a></td>
                    <td data-label="Khách"><c:out value="${order.customer()}"/></td>
                    <td data-label="Tổng" class="num"><fmt:formatNumber value="${order.total()}" maxFractionDigits="0"/> ₫</td>
                    <td data-label="Ngày đặt" class="nowrap"><c:out value="${order.createdAtText()}"/></td>
                    <td data-label="Trạng thái"><span class="badge badge-${order.statusTone()}"><c:out value="${order.statusLabel()}"/></span></td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </c:otherwise>
      </c:choose>
    </section>

    <c:if test="${totalPages > 1}">
      <nav class="pager" aria-label="Phân trang">
        <span>Trang <c:out value="${page}"/> / <c:out value="${totalPages}"/> · <c:out value="${totalCount}"/> đơn</span>
        <span class="pager-links">
          <c:if test="${not empty prevUrl}">
            <a class="btn btn-secondary btn-sm" href="${prevUrl}">Trang trước</a>
          </c:if>
          <c:if test="${not empty nextUrl}">
            <a class="btn btn-secondary btn-sm" href="${nextUrl}">Trang sau</a>
          </c:if>
        </span>
      </nav>
    </c:if>

<%@ include file="foot.jspf" %>

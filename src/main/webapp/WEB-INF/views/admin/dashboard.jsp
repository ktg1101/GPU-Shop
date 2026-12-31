<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ include file="head.jspf" %>

    <div class="page-head">
      <h1 class="page-title">Tổng quan</h1>
      <span class="page-meta">Cập nhật <c:out value="${updatedAt}"/></span>
    </div>

    <c:if test="${not empty discrepancies}">
      <div class="alert" role="alert">
        <strong>Lệch kho:</strong>
        <ul class="alert-list">
          <c:forEach var="item" items="${discrepancies}">
            <li><c:out value="${item.sku()}"/> – <c:out value="${item.name()}"/>: tồn thực <c:out value="${item.onHand()}"/>, sổ kho <c:out value="${item.ledger()}"/>.</li>
          </c:forEach>
        </ul>
      </div>
    </c:if>

    <p class="note">Dữ liệu mẫu để thiết kế giao diện; thao tác quản trị sẽ hoạt động khi nối xong phần nghiệp vụ.</p>
    <%@ include file="notices.jspf" %>

    <c:url var="confirmedUrl" value="/admin/orders"><c:param name="status" value="CONFIRMED"/></c:url>
    <c:url var="packingUrl" value="/admin/orders"><c:param name="status" value="PACKING"/></c:url>
    <c:url var="shippedUrl" value="/admin/orders"><c:param name="status" value="SHIPPED"/></c:url>
    <c:url var="lowStockUrl" value="/admin/inventory"/>

    <section class="stats" aria-label="Số liệu nhanh">
      <a class="stat" href="${confirmedUrl}">
        <span class="stat-label">Chờ đóng gói</span>
        <span class="stat-num"><c:out value="${countConfirmed}"/></span>
      </a>
      <a class="stat" href="${packingUrl}">
        <span class="stat-label">Đang đóng gói</span>
        <span class="stat-num"><c:out value="${countPacking}"/></span>
      </a>
      <a class="stat" href="${shippedUrl}">
        <span class="stat-label">Đang giao</span>
        <span class="stat-num"><c:out value="${countShipped}"/></span>
      </a>
      <a class="stat" href="${lowStockUrl}">
        <span class="stat-label">Sắp hết</span>
        <span class="stat-num"><c:out value="${countLow}"/></span>
      </a>
    </section>

    <section class="section" aria-labelledby="pending-title">
      <div class="section-head">
        <h2 class="section-title" id="pending-title">Đơn chờ xử lý</h2>
      </div>
      <c:choose>
        <c:when test="${empty pendingOrders}">
          <p class="empty">Không có đơn chờ xử lý</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table class="table">
              <thead>
                <tr>
                  <th>Mã</th>
                  <th>Khách</th>
                  <th class="num">Tổng</th>
                  <th>Đặt lúc</th>
                  <th>Trạng thái</th>
                  <th>Mở</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="order" items="${pendingOrders}">
                  <tr>
                    <td data-label="Mã"><a href="<c:url value='/admin/orders/${order.id()}'/>">#<c:out value="${order.id()}"/></a></td>
                    <td data-label="Khách"><c:out value="${order.customer()}"/></td>
                    <td data-label="Tổng" class="num"><fmt:formatNumber value="${order.total()}" maxFractionDigits="0"/> ₫</td>
                    <td data-label="Đặt lúc" class="nowrap"><c:out value="${order.createdAtText()}"/></td>
                    <td data-label="Trạng thái"><span class="badge badge-${order.statusTone()}"><c:out value="${order.statusLabel()}"/></span></td>
                    <td data-label="Mở"><a class="link-action" href="<c:url value='/admin/orders/${order.id()}'/>">Mở</a></td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </c:otherwise>
      </c:choose>
    </section>

    <section class="section" aria-labelledby="low-title">
      <div class="section-head">
        <h2 class="section-title" id="low-title">Tồn thấp</h2>
      </div>
      <c:choose>
        <c:when test="${empty lowStock}">
          <p class="empty">Không có sản phẩm sắp hết</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table class="table">
              <thead>
                <tr>
                  <th>SKU</th>
                  <th>Tên</th>
                  <th class="num">Còn bán được</th>
                  <th>Nhập kho</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="stock" items="${lowStock}">
                  <c:url var="restockUrl" value="/admin/inventory/restock"><c:param name="sku" value="${stock.sku()}"/></c:url>
                  <tr>
                    <td data-label="SKU"><c:out value="${stock.sku()}"/></td>
                    <td data-label="Tên"><span class="brand-name ${stock.markClass()}"><c:out value="${stock.name()}"/></span></td>
                    <td data-label="Còn bán được" class="num"><c:out value="${stock.available()}"/></td>
                    <td data-label="Nhập kho"><a class="btn btn-secondary btn-sm" href="${restockUrl}">Nhập kho</a></td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </c:otherwise>
      </c:choose>
    </section>

<%@ include file="foot.jspf" %>

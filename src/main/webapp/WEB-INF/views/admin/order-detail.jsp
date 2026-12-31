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
        <a class="btn gho" href="<c:url value='/admin/orders'/>">Danh sách đơn</a>
      </div>
    </header>

    <%@ include file="notices.jspf" %>

    <p class="note">Dữ liệu mẫu; thao tác sẽ hoạt động khi nối xong phần nghiệp vụ.</p>

    <c:if test="${order.canPack() or order.canShip() or order.canComplete() or order.canCancel() or order.canReturn()}">
      <div class="page-actions order-actions" role="group" aria-label="Thao tác đơn">
        <c:if test="${order.canPack()}">
          <a class="btn pri" href="<c:url value='/admin/orders/${order.id()}/pack'/>">Đóng gói</a>
        </c:if>
        <c:if test="${order.canShip()}">
          <a class="btn pri" href="<c:url value='/admin/orders/${order.id()}/ship'/>">Giao hàng</a>
        </c:if>
        <c:if test="${order.canComplete()}">
          <a class="btn pri" href="<c:url value='/admin/orders/${order.id()}/complete'/>">Hoàn tất</a>
        </c:if>
        <c:if test="${order.canCancel()}">
          <a class="btn btn-danger" href="<c:url value='/admin/orders/${order.id()}/cancel'/>">Hủy</a>
        </c:if>
        <c:if test="${order.canReturn()}">
          <a class="btn btn-danger" href="<c:url value='/admin/orders/${order.id()}/return'/>">Hoàn hàng</a>
        </c:if>
      </div>
    </c:if>

    <section class="card" aria-labelledby="info-title">
      <h2 class="card-title" id="info-title">Thông tin giao hàng</h2>
      <div class="detail-grid">
        <div class="detail-item"><span class="label">Người nhận</span><span class="value"><c:out value="${order.recipientName()}"/></span></div>
        <div class="detail-item"><span class="label">Số điện thoại</span><span class="value"><c:out value="${order.recipientPhone()}"/></span></div>
        <div class="detail-item"><span class="label">Địa chỉ</span><span class="value"><c:out value="${order.shippingAddress()}"/></span></div>
        <div class="detail-item"><span class="label">Hình thức thanh toán</span><span class="value"><c:out value="${order.paymentLabel()}"/></span></div>
        <div class="detail-item"><span class="label">Trạng thái</span><span class="value"><span class="badge badge-${order.statusTone()}"><c:out value="${order.statusLabel()}"/></span></span></div>
        <div class="detail-item"><span class="label">Ngày đặt</span><span class="value"><c:out value="${order.createdAtText()}"/></span></div>
      </div>

      <h2 class="card-title" id="lines-title">Dòng hàng</h2>
      <div class="table-wrap">
        <table class="table" aria-labelledby="lines-title">
          <thead>
            <tr>
              <th>SKU</th>
              <th>Tên</th>
              <th class="num">Đơn giá</th>
              <th class="num">Số lượng</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach var="line" items="${order.lines()}">
              <tr>
                <td data-label="SKU"><c:out value="${line.sku()}"/></td>
                <td data-label="Tên"><c:out value="${line.productName()}"/></td>
                <td data-label="Đơn giá" class="num"><fmt:formatNumber value="${line.unitPrice()}" maxFractionDigits="0"/> ₫</td>
                <td data-label="Số lượng" class="num"><c:out value="${line.quantity()}"/></td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
      <div class="total-line">
        <span>Tổng</span>
        <span><fmt:formatNumber value="${order.total()}" maxFractionDigits="0"/> ₫</span>
      </div>
    </section>

    <section class="card" aria-labelledby="history-title">
      <h2 class="card-title" id="history-title">Lịch sử trạng thái</h2>
      <ol class="history">
        <c:forEach var="event" items="${order.history()}">
          <li>
            <span class="at"><c:out value="${event.at()}"/></span>
            <strong><c:out value="${event.label()}"/></strong>
            <span class="by"><c:out value="${event.by()}"/></span>
          </li>
        </c:forEach>
      </ol>
    </section>

<%@ include file="foot.jspf" %>

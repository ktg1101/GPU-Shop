<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ include file="head.jspf" %>

    <c:url var="todayUrl" value="/admin"><c:param name="range" value="today"/></c:url>
    <c:url var="weekUrl" value="/admin"><c:param name="range" value="7d"/></c:url>
    <c:url var="monthUrl" value="/admin"><c:param name="range" value="30d"/></c:url>
    <c:url var="tabConfirmedUrl" value="/admin"><c:param name="tab" value="confirmed"/></c:url>
    <c:url var="tabPackingUrl" value="/admin"><c:param name="tab" value="packing"/></c:url>
    <c:url var="ordersUrl" value="/admin/orders"/>

    <header class="page-top">
      <div class="page-heading">
        <p class="eyebrow">GPUSHOP / TỔNG QUAN</p>
        <h1>Tổng quan</h1>
        <p class="page-sub"><c:out value="${pageSubtitle}"/></p>
      </div>
      <div class="page-actions">
        <nav class="seg" aria-label="Khoảng thời gian">
          <a class="${activeRange == 'today' ? 'on' : ''}" href="${todayUrl}" aria-current="${activeRange == 'today' ? 'page' : 'false'}">Hôm nay</a>
          <a class="${activeRange == '7d' ? 'on' : ''}" href="${weekUrl}" aria-current="${activeRange == '7d' ? 'page' : 'false'}">7 ngày</a>
          <a class="${activeRange == '30d' ? 'on' : ''}" href="${monthUrl}" aria-current="${activeRange == '30d' ? 'page' : 'false'}">30 ngày</a>
        </nav>
        <a class="icobtn refresh-btn" href="<c:url value='/admin'/>" aria-label="Làm mới">
          <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><path d="M20 11a8 8 0 10-2.3 6.3"/><path d="M20 5v6h-6"/></svg>
        </a>
        <a class="btn pri" href="${ordersUrl}">Xem đơn chờ →</a>
      </div>
    </header>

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
    <%@ include file="notices.jspf" %>

    <section class="card hero-card" aria-labelledby="today-title">
      <div class="card-head">
        <div class="hero-head">
          <h2 id="today-title">Đơn hôm nay</h2>
          <ul class="legend" aria-label="Chú giải trạng thái">
            <li><i class="shape shape-wait" aria-hidden="true"></i>Chờ đóng gói</li>
            <li><i class="shape shape-done" aria-hidden="true"></i>Hoàn tất</li>
            <li><i class="shape shape-ship" aria-hidden="true"></i>Đang giao</li>
            <li><i class="shape shape-cancel" aria-hidden="true"></i>Hủy / hoàn</li>
          </ul>
        </div>
        <span class="pill-sel">Mọi trạng thái ▾</span>
      </div>

      <div class="hero">
        <div class="hero-summary">
          <p class="bignum"><b><c:out value="${todayTotal}"/></b><em>đơn hôm nay</em></p>
          <p class="hero-note"><c:out value="${todayCompleted}"/> đã hoàn tất · <c:out value="${todayInProgress}"/> đang xử lý · <c:out value="${todayCancelled}"/> hủy hoặc hoàn. Mỗi chấm là một đơn, theo giờ tạo đơn.</p>
          <dl class="hero-stats">
            <div class="hero-stat"><dt>Tỉ lệ hoàn tất</dt><dd><c:out value="${todayPercentText}"/></dd></div>
            <div class="hero-stat"><dt>Thời gian xử lý trung bình</dt><dd><c:out value="${todayAvgText}"/></dd></div>
            <div class="hero-stat"><dt>Giờ cao điểm</dt><dd><c:out value="${todayPeakText}"/></dd></div>
          </dl>
        </div>
        <div class="chart-wrap">
          <div class="chart" role="group" aria-label="<c:out value='${chartLabel}'/>">
            <c:forEach var="bucket" items="${chartHours}">
              <div class="chart-col<c:if test="${bucket.hour() > nowHour}"> future</c:if><c:if test="${bucket.hour() == peakHour}"> peak <c:out value="${bucket.tipAlign()}"/></c:if>" role="img" aria-label="<c:out value='${bucket.summaryLabel()}'/>" title="<c:out value='${bucket.summaryLabel()}'/>"<c:if test="${bucket.hour() == peakHour}"> data-tip="<c:out value='${bucket.tip()}'/>"</c:if>>
                <c:choose>
                  <c:when test="${bucket.hour() > nowHour or bucket.isEmpty()}">
                    <i class="dot dot-empty"></i>
                  </c:when>
                  <c:otherwise>
                    <c:forEach begin="1" end="${bucket.completed()}"><i class="shape shape-done"></i></c:forEach>
                    <c:forEach begin="1" end="${bucket.shipping()}"><i class="shape shape-ship"></i></c:forEach>
                    <c:forEach begin="1" end="${bucket.waiting()}"><i class="shape shape-wait"></i></c:forEach>
                    <c:forEach begin="1" end="${bucket.cancelled()}"><i class="shape shape-cancel"></i></c:forEach>
                  </c:otherwise>
                </c:choose>
              </div>
            </c:forEach>
          </div>
          <div class="axis" aria-hidden="true"><span>00</span><span>04</span><span>08</span><span>12</span><span>16</span><span>20</span><span>24</span></div>
          <div class="sr-only">
            <table>
              <caption>Số đơn theo giờ và trạng thái trong ngày (dữ liệu mẫu)</caption>
              <thead>
                <tr>
                  <th scope="col">Giờ</th>
                  <th scope="col">Hoàn tất</th>
                  <th scope="col">Đang giao</th>
                  <th scope="col">Chờ đóng gói</th>
                  <th scope="col">Hủy/hoàn</th>
                  <th scope="col">Tổng</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="row" items="${chartHours}">
                  <tr>
                    <th scope="row"><c:out value="${row.label()}"/></th>
                    <td><c:out value="${row.completed()}"/></td>
                    <td><c:out value="${row.shipping()}"/></td>
                    <td><c:out value="${row.waiting()}"/></td>
                    <td><c:out value="${row.cancelled()}"/></td>
                    <td><c:out value="${row.count()}"/></td>
                  </tr>
                </c:forEach>
                <tr>
                  <th scope="row">Tổng</th>
                  <td><c:out value="${todayCompleted}"/></td>
                  <td><c:out value="${todayShipping}"/></td>
                  <td><c:out value="${todayWaiting}"/></td>
                  <td><c:out value="${todayCancelled}"/></td>
                  <td><c:out value="${todayTotal}"/></td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <c:if test="${not empty oldestPending}">
        <div class="quick">
          <p><b>Đơn chờ lâu nhất #<c:out value="${oldestPending.id()}"/></b> · <c:out value="${oldestPending.customer()}"/> — <span>đã chờ <c:out value="${oldestWaitText}"/></span></p>
          <c:choose>
            <c:when test="${oldestPending.canPack()}">
              <a class="btn pri sm" href="<c:url value='/admin/orders/${oldestPending.id()}/pack'/>">Đóng gói ngay</a>
            </c:when>
            <c:otherwise>
              <a class="btn pri sm" href="<c:url value='/admin/orders/${oldestPending.id()}/ship'/>">Giao hàng ngay</a>
            </c:otherwise>
          </c:choose>
        </div>
      </c:if>
    </section>

    <div class="grid2">
      <section class="card colflex" aria-labelledby="pending-title">
        <div class="card-head">
          <div class="card-head-left">
            <h2 id="pending-title">Đơn chờ xử lý</h2>
            <div class="tabs-mini">
              <a class="${activeTab == 'confirmed' ? 'on' : ''}" href="${tabConfirmedUrl}" aria-current="${activeTab == 'confirmed' ? 'page' : 'false'}">Chờ đóng gói <b><c:out value="${countConfirmed}"/></b></a>
              <a class="${activeTab == 'packing' ? 'on' : ''}" href="${tabPackingUrl}" aria-current="${activeTab == 'packing' ? 'page' : 'false'}">Đang đóng gói <b><c:out value="${countPacking}"/></b></a>
            </div>
          </div>
          <a class="more" href="${ordersUrl}">Tất cả đơn →</a>
        </div>

        <c:choose>
          <c:when test="${empty pendingOrders}">
            <p class="empty">Không có đơn chờ xử lý</p>
          </c:when>
          <c:otherwise>
            <div class="order-list">
              <c:forEach var="order" items="${pendingOrders}">
                <div class="row">
                  <span class="ava" aria-hidden="true"><c:out value="${order.initials()}"/></span>
                  <div class="rmain">
                    <b class="rmain-title"><a href="<c:url value='/admin/orders/${order.id()}'/>">#<c:out value="${order.id()}"/></a> · <c:out value="${order.customer()}"/></b>
                    <span class="rsub"><c:out value="${order.firstLineSummary()}"/> · <c:out value="${order.totalText()}"/> · <c:out value="${order.shortCreatedAt()}"/></span>
                  </div>
                  <div class="steps" title="<c:out value='${order.statusLabel()}'/>">
                    <small>Tiến trình</small>
                    <div aria-hidden="true"><c:forEach var="step" begin="1" end="5"><i class="${step <= order.progress() ? 'on' : ''}"></i></c:forEach></div>
                    <span class="sr-only">Tiến trình: <c:out value="${order.statusLabel()}"/> (bước <c:out value="${order.progress()}"/>/5)</span>
                  </div>
                  <span class="badge badge-${order.statusTone()}"><c:out value="${order.statusLabel()}"/></span>
                  <div class="acts">
                    <c:if test="${order.canPack()}">
                      <a class="btn pri sm" href="<c:url value='/admin/orders/${order.id()}/pack'/>">Đóng gói</a>
                    </c:if>
                    <c:if test="${order.canShip()}">
                      <a class="btn pri sm" href="<c:url value='/admin/orders/${order.id()}/ship'/>">Giao hàng</a>
                    </c:if>
                    <c:if test="${order.canCancel()}">
                      <a class="btn gho sm" href="<c:url value='/admin/orders/${order.id()}/cancel'/>">Hủy</a>
                    </c:if>
                  </div>
                </div>
              </c:forEach>
            </div>
          </c:otherwise>
        </c:choose>

        <div class="listfoot">Hiển thị <c:out value="${shownCount}"/>/<c:out value="${totalPending}"/> đơn chờ · <a href="${ordersUrl}">Xem tất cả đơn chờ →</a></div>
      </section>

      <section class="card colflex" aria-labelledby="needs-title">
        <div class="card-head">
          <h2 id="needs-title">Cần bạn xử lý <span class="nu-badge"><c:out value="${needsCount}"/></span></h2>
          <a class="more" href="${ordersUrl}">Mở hàng đợi →</a>
        </div>

        <c:choose>
          <c:when test="${empty needsItems}">
            <p class="empty">Không có sản phẩm sắp hết</p>
          </c:when>
          <c:otherwise>
            <c:forEach var="item" items="${needsItems}">
              <div class="nu">
                <div class="nu-top">
                  <span class="chip ${item.chipTone()}"><c:out value="${item.chip()}"/></span>
                  <span><c:out value="${item.meta()}"/></span>
                </div>
                <b class="nu-title"><c:out value="${item.title()}"/></b>
                <p><c:out value="${item.subtitle()}"/></p>
                <div class="acts">
                  <a class="btn pri sm" href="<c:url value='${item.primaryUrl()}'/>"><c:out value="${item.primaryLabel()}"/></a>
                  <a class="btn gho sm" href="<c:url value='${item.secondaryUrl()}'/>"><c:out value="${item.secondaryLabel()}"/></a>
                </div>
              </div>
            </c:forEach>
          </c:otherwise>
        </c:choose>

        <p class="nu-foot">Cập nhật <c:out value="${updatedAt}"/> · Dữ liệu mẫu; thao tác sẽ hoạt động khi nối xong phần nghiệp vụ.</p>
      </section>
    </div>

<%@ include file="foot.jspf" %>

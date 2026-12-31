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

    <p class="note">Dữ liệu mẫu; khóa/mở khóa sẽ hoạt động khi nối xong phần nghiệp vụ.</p>

    <section class="card">
      <c:choose>
        <c:when test="${empty users}">
          <p class="empty">Không có tài khoản.</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table class="table table-users">
              <thead>
                <tr>
                  <th>Tên đăng nhập</th>
                  <th>Email</th>
                  <th>Vai trò</th>
                  <th>Ngày tạo</th>
                  <th>Trạng thái</th>
                  <th class="actions">Thao tác</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="user" items="${users}">
                  <tr>
                    <td data-label="Tên đăng nhập"><c:out value="${user.username()}"/></td>
                    <td data-label="Email"><c:out value="${user.email()}"/></td>
                    <td data-label="Vai trò"><c:out value="${user.roleLabel()}"/></td>
                    <td data-label="Ngày tạo" class="nowrap"><c:out value="${user.createdText()}"/></td>
                    <td data-label="Trạng thái"><span class="badge badge-${user.statusTone()}"><c:out value="${user.statusLabel()}"/></span></td>
                    <td data-label="Thao tác" class="actions">
                      <div class="row-actions">
                        <c:choose>
                          <c:when test="${user.self()}">
                            <span class="meta">Không thể tự khóa</span>
                          </c:when>
                          <c:when test="${user.active()}">
                            <a class="link-action link-danger" href="<c:url value='/admin/users/${user.id()}/lock'/>">Khóa</a>
                          </c:when>
                          <c:otherwise>
                            <a class="link-action" href="<c:url value='/admin/users/${user.id()}/unlock'/>">Mở khóa</a>
                          </c:otherwise>
                        </c:choose>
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

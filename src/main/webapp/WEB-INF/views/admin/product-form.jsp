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

    <p class="note">Dữ liệu mẫu; lưu sản phẩm sẽ hoạt động khi nối xong phần nghiệp vụ.</p>

    <form action="<c:url value='${formAction}'/>" method="post" class="form-card" novalidate>
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">

      <div class="form-grid">
        <div class="field">
          <label for="sku">SKU</label>
          <input id="sku" name="sku" type="text" autocapitalize="characters" spellcheck="false"
                 value="<c:out value='${form.sku()}'/>">
        </div>
        <div class="field">
          <label for="name">Tên sản phẩm</label>
          <input id="name" name="name" type="text" value="<c:out value='${form.name()}'/>">
        </div>

        <div class="field">
          <label for="price">Giá (₫)</label>
          <input id="price" name="price" type="number" min="1" step="1" inputmode="numeric"
                 value="<c:out value='${form.price()}'/>" aria-invalid="${not empty errors['price']}" aria-describedby="price-error">
          <p class="field-error" id="price-error"><c:out value="${errors['price']}"/></p>
        </div>
        <div class="field">
          <label for="chip">Chip</label>
          <input id="chip" name="chip" type="text" value="<c:out value='${form.chip()}'/>">
        </div>

        <div class="field">
          <label for="brand">Hãng card</label>
          <input id="brand" name="brand" type="text" value="<c:out value='${form.brand()}'/>">
        </div>
        <div class="field">
          <label for="warrantyMonths">Bảo hành (tháng)</label>
          <input id="warrantyMonths" name="warrantyMonths" type="number" min="0" step="1" inputmode="numeric"
                 value="<c:out value='${form.warrantyMonths()}'/>" aria-invalid="${not empty errors['warrantyMonths']}" aria-describedby="warrantyMonths-error">
          <p class="field-error" id="warrantyMonths-error"><c:out value="${errors['warrantyMonths']}"/></p>
        </div>

        <div class="field">
          <label for="vramGb">VRAM (GB)</label>
          <input id="vramGb" name="vramGb" type="number" min="1" step="1" inputmode="numeric"
                 value="<c:out value='${form.vramGb()}'/>" aria-invalid="${not empty errors['vramGb']}" aria-describedby="vramGb-error">
          <p class="field-error" id="vramGb-error"><c:out value="${errors['vramGb']}"/></p>
        </div>
        <div class="field">
          <label for="memoryType">Loại nhớ</label>
          <input id="memoryType" name="memoryType" type="text" value="<c:out value='${form.memoryType()}'/>">
        </div>

        <div class="field">
          <label for="busWidthBit">Bus (bit)</label>
          <input id="busWidthBit" name="busWidthBit" type="number" min="1" step="1" inputmode="numeric"
                 value="<c:out value='${form.busWidthBit()}'/>" aria-invalid="${not empty errors['busWidthBit']}" aria-describedby="busWidthBit-error">
          <p class="field-error" id="busWidthBit-error"><c:out value="${errors['busWidthBit']}"/></p>
        </div>
        <div class="field">
          <label for="tdpW">TDP (W)</label>
          <input id="tdpW" name="tdpW" type="number" min="1" step="1" inputmode="numeric"
                 value="<c:out value='${form.tdpW()}'/>" aria-invalid="${not empty errors['tdpW']}" aria-describedby="tdpW-error">
          <p class="field-error" id="tdpW-error"><c:out value="${errors['tdpW']}"/></p>
        </div>

        <div class="field">
          <label for="psuMinW">Nguồn tối thiểu (W)</label>
          <input id="psuMinW" name="psuMinW" type="number" min="1" step="1" inputmode="numeric"
                 value="<c:out value='${form.psuMinW()}'/>" aria-invalid="${not empty errors['psuMinW']}" aria-describedby="psuMinW-error">
          <p class="field-error" id="psuMinW-error"><c:out value="${errors['psuMinW']}"/></p>
        </div>
        <div class="field">
          <label for="lengthMm">Dài (mm)</label>
          <input id="lengthMm" name="lengthMm" type="number" min="1" step="1" inputmode="numeric"
                 value="<c:out value='${form.lengthMm()}'/>" aria-invalid="${not empty errors['lengthMm']}" aria-describedby="lengthMm-error">
          <p class="field-error" id="lengthMm-error"><c:out value="${errors['lengthMm']}"/></p>
        </div>

        <div class="field">
          <label for="slotWidth">Độ dày (slot)</label>
          <input id="slotWidth" name="slotWidth" type="number" min="0.1" step="0.1" inputmode="decimal"
                 value="<c:out value='${form.slotWidth()}'/>" aria-invalid="${not empty errors['slotWidth']}" aria-describedby="slotWidth-error">
          <p class="field-error" id="slotWidth-error"><c:out value="${errors['slotWidth']}"/></p>
        </div>
      </div>

      <div class="form-actions">
        <button type="submit" class="btn" disabled>Lưu (sắp có)</button>
        <a class="btn btn-secondary" href="<c:url value='${backUrl}'/>">Quay lại</a>
      </div>
    </form>

<%@ include file="foot.jspf" %>

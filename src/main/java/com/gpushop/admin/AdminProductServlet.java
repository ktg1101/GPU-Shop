package com.gpushop.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Form thêm/sửa sản phẩm và trang xác nhận ngừng bán. Chưa xử lý POST. */
public final class AdminProductServlet extends HttpServlet {
    private static final List<String> FORM_FIELDS = List.of("sku", "name", "price", "chip", "brand",
            "warrantyMonths", "vramGb", "memoryType", "busWidthBit", "tdpW", "psuMinW", "lengthMm", "slotWidth");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String[] parts = pathInfo.substring(1).split("/");
        request.setAttribute("activeNav", "products");

        if (parts.length == 1 && "new".equals(parts[0])) {
            showForm(request, response, null);
            return;
        }
        if (parts.length != 2) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        AdminMockData.Product product = AdminMockData.findProduct(parts[0]).orElse(null);
        if (product == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        switch (parts[1]) {
            case "edit" -> showForm(request, response, product);
            case "deactivate" -> showDeactivate(request, response, product);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, AdminMockData.Product product)
            throws ServletException, IOException {
        String state = request.getParameter("state");
        boolean errorState = "error".equals(state);
        boolean hasParams = FORM_FIELDS.stream().anyMatch(name -> request.getParameter(name) != null);

        AdminMockData.ProductForm form;
        if (hasParams) {
            form = new AdminMockData.ProductForm(param(request, "sku"), param(request, "name"),
                    param(request, "price"), param(request, "chip"), param(request, "brand"),
                    param(request, "warrantyMonths"), param(request, "vramGb"), param(request, "memoryType"),
                    param(request, "busWidthBit"), param(request, "tdpW"), param(request, "psuMinW"),
                    param(request, "lengthMm"), param(request, "slotWidth"));
        } else if (product == null) {
            form = errorState
                    ? new AdminMockData.ProductForm("NV-5090", "GeForce RTX 5090", "0", "RTX 5090", "ASUS",
                            "-1", "0", "GDDR7", "0", "0", "0", "0", "0")
                    : AdminMockData.ProductForm.blank();
        } else {
            form = AdminMockData.ProductForm.from(product);
            if (errorState) {
                form = form.withInvalidDemoNumbers();
            }
        }
        Map<String, String> errors = errorState ? validate(form) : Map.of();

        request.setAttribute("form", form);
        request.setAttribute("errors", errors);
        request.setAttribute("isEdit", product != null);
        request.setAttribute("formAction", AdminSupport.currentPath(request));
        request.setAttribute("backUrl", "/admin/products");
        AdminSupport.chrome(request, "products");
        AdminSupport.pageHead(request, "GPUSHOP / SẢN PHẨM",
                product == null ? "Thêm sản phẩm" : "Sửa sản phẩm",
                product == null ? "Nhập thông tin card đồ họa mới" : "Cập nhật thông tin card đồ họa");
        AdminSupport.notice(request, "Đã lưu sản phẩm.", "Không thể lưu sản phẩm. Vui lòng kiểm tra lại.",
                "Dữ liệu vừa được thay đổi. Hãy tải lại trang.");
        request.getRequestDispatcher("/WEB-INF/views/admin/product-form.jsp").forward(request, response);
    }

    private void showDeactivate(HttpServletRequest request, HttpServletResponse response,
                                AdminMockData.Product product) throws ServletException, IOException {
        if (!product.active()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        request.setAttribute("confirmTarget", "Sản phẩm " + product.sku() + " – " + product.name() + ".");
        request.setAttribute("confirmConsequence",
                "Sản phẩm sẽ ngừng bán và không còn hiển thị trên cửa hàng.");
        request.setAttribute("confirmButton", "Ngừng bán (sắp có)");
        request.setAttribute("confirmButtonClass", "btn btn-danger");
        request.setAttribute("confirmAction", AdminSupport.currentPath(request));
        request.setAttribute("confirmBack", "/admin/products");
        AdminSupport.chrome(request, "products");
        AdminSupport.pageHead(request, "GPUSHOP / XÁC NHẬN", "Ngừng bán sản phẩm",
                "Kiểm tra kỹ trước khi thực hiện.");
        request.getRequestDispatcher("/WEB-INF/views/admin/confirm.jsp").forward(request, response);
    }

    private static String param(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    private static Map<String, String> validate(AdminMockData.ProductForm form) {
        Map<String, String> errors = new LinkedHashMap<>();
        BigDecimal price = decimal(form.price());
        if (price == null || price.signum() <= 0) {
            errors.put("price", "Giá phải lớn hơn 0.");
        }
        Integer warranty = integer(form.warrantyMonths());
        if (warranty == null || warranty < 0) {
            errors.put("warrantyMonths", "Bảo hành phải lớn hơn hoặc bằng 0.");
        }
        Integer vram = integer(form.vramGb());
        if (vram == null || vram <= 0) {
            errors.put("vramGb", "VRAM phải lớn hơn 0.");
        }
        Integer bus = integer(form.busWidthBit());
        if (bus == null || bus <= 0) {
            errors.put("busWidthBit", "Bus phải lớn hơn 0.");
        }
        Integer tdp = integer(form.tdpW());
        if (tdp == null || tdp <= 0) {
            errors.put("tdpW", "TDP phải lớn hơn 0.");
        }
        Integer psu = integer(form.psuMinW());
        if (psu == null || psu <= 0) {
            errors.put("psuMinW", "Nguồn tối thiểu phải lớn hơn 0.");
        }
        Integer length = integer(form.lengthMm());
        if (length == null || length <= 0) {
            errors.put("lengthMm", "Dài phải lớn hơn 0.");
        }
        BigDecimal slot = decimal(form.slotWidth());
        if (slot == null || slot.signum() <= 0) {
            errors.put("slotWidth", "Độ dày phải lớn hơn 0.");
        }
        return errors;
    }

    private static Integer integer(String value) {
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static BigDecimal decimal(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(value.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

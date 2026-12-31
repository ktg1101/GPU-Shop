package com.gpushop.admin;

import com.gpushop.order.OrderStatus;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Tổng quan quản trị (bản v2 — mục 12.2). Tạm trả dữ liệu mẫu; khi có service sẽ thay bằng dữ liệu thật. */
public final class AdminDashboardServlet extends HttpServlet {
    private static final int PENDING_LIMIT = 5;
    private static final int NEEDS_LIMIT = 3;

    /** Một mục trong thẻ "Cần bạn xử lý" (đơn chờ lâu nhất hoặc SKU sắp hết). */
    public record NeedItem(String chip, String chipTone, String meta, String title, String subtitle,
                           String primaryLabel, String primaryUrl, String secondaryLabel, String secondaryUrl) {
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Instant now = AdminMockData.SAMPLE_NOW;
        boolean empty = AdminSupport.isEmptyState(request);
        String tab = "packing".equals(request.getParameter("tab")) ? "packing" : "confirmed";
        String range = request.getParameter("range");
        if (!"7d".equals(range) && !"30d".equals(range)) {
            range = "today";
        }

        List<AdminMockData.Order> pending = AdminSupport.pendingOrders(empty);
        long countConfirmed = AdminSupport.countStatus(OrderStatus.CONFIRMED, empty);
        long countPacking = AdminSupport.countStatus(OrderStatus.PACKING, empty);
        int totalPending = pending.size();
        OrderStatus tabStatus = "packing".equals(tab) ? OrderStatus.PACKING : OrderStatus.CONFIRMED;
        List<AdminMockData.Order> shown = pending.stream()
                .filter(order -> order.status() == tabStatus)
                .limit(PENDING_LIMIT)
                .toList();

        List<AdminMockData.Stock> lowStock = empty ? List.of() : AdminMockData.STOCKS.stream()
                .filter(AdminMockData.Stock::low)
                .sorted(Comparator.comparingInt(AdminMockData.Stock::available))
                .toList();

        AdminMockData.Order oldest = pending.isEmpty() ? null : pending.get(0);
        List<NeedItem> needs = new ArrayList<>();
        if (oldest != null) {
            needs.add(new NeedItem("Chờ lâu nhất", "warn", AdminMockData.waitText(oldest.createdAt(), now),
                    "Đơn #" + oldest.id() + " — " + oldest.customer(),
                    oldest.statusLabel() + " · " + oldest.totalText() + " · " + oldest.firstLineSummary(),
                    oldest.handleActionLabel(), oldest.handleActionPath(),
                    "Hủy", "/admin/orders/" + oldest.id() + "/cancel"));
        }
        for (AdminMockData.Stock stock : lowStock) {
            if (needs.size() >= NEEDS_LIMIT) {
                break;
            }
            needs.add(new NeedItem("Sắp hết", "warn", "còn " + stock.available(),
                    stock.sku() + " — " + stock.name(),
                    "Còn bán được " + stock.available() + " · ngưỡng ≤ 3",
                    "Nhập kho", "/admin/inventory/restock?sku=" + AdminSupport.encode(stock.sku()),
                    "Xem", "/admin/inventory"));
        }

        List<AdminMockData.HourBucket> hours = empty ? AdminMockData.emptyHours() : AdminMockData.TODAY_HOURS;
        int todayTotal = 0;
        int todayCompleted = 0;
        int todayShipping = 0;
        int todayWaiting = 0;
        int todayCancelled = 0;
        int handleMinutesTotal = 0;
        int peakHour = -1;
        int peakCount = 0;
        for (AdminMockData.HourBucket bucket : hours) {
            todayTotal += bucket.count();
            todayCompleted += bucket.completed();
            todayShipping += bucket.shipping();
            todayWaiting += bucket.waiting();
            todayCancelled += bucket.cancelled();
            handleMinutesTotal += bucket.completed() * AdminMockData.handlingMinutes(bucket.hour());
            if (bucket.count() > peakCount) {
                peakCount = bucket.count();
                peakHour = bucket.hour();
            }
        }
        int todayInProgress = todayShipping + todayWaiting;
        String percentText = todayTotal == 0 ? "—" : Math.round(todayCompleted * 100.0 / todayTotal) + "%";
        String avgText = todayCompleted == 0 ? "—"
                : durationText(Math.round((float) handleMinutesTotal / todayCompleted));
        String peakText = peakHour < 0 || todayTotal == 0 ? "—" : String.format("%02d:00", peakHour);

        List<AdminMockData.Discrepancy> discrepancies = "1".equals(request.getParameter("reconcile"))
                ? AdminMockData.DISCREPANCIES
                : List.of();

        AdminSupport.chrome(request, "dashboard");
        AdminSupport.pageHead(request, "GPUSHOP / TỔNG QUAN", "Tổng quan",
                AdminMockData.dateLine(now) + " · Cập nhật " + AdminMockData.CLOCK.format(now));
        AdminSupport.notice(request, "Đã tải lại dữ liệu.", "Không thể tải dữ liệu. Vui lòng thử lại.",
                "Dữ liệu vừa được thay đổi. Hãy tải lại trang.");

        request.setAttribute("pendingOrders", shown);
        request.setAttribute("shownCount", shown.size());
        request.setAttribute("totalPending", totalPending);
        request.setAttribute("countConfirmed", countConfirmed);
        request.setAttribute("countPacking", countPacking);
        request.setAttribute("activeTab", tab);
        request.setAttribute("activeRange", range);
        request.setAttribute("lowStock", lowStock);
        request.setAttribute("needsItems", needs);
        request.setAttribute("needsCount", needs.size());
        request.setAttribute("oldestPending", oldest);
        request.setAttribute("oldestWaitText", oldest == null ? "" : AdminMockData.waitText(oldest.createdAt(), now));
        request.setAttribute("chartHours", hours);
        request.setAttribute("nowHour", AdminMockData.SAMPLE_NOW_HOUR);
        request.setAttribute("todayTotal", todayTotal);
        request.setAttribute("todayCompleted", todayCompleted);
        request.setAttribute("todayShipping", todayShipping);
        request.setAttribute("todayWaiting", todayWaiting);
        request.setAttribute("todayInProgress", todayInProgress);
        request.setAttribute("todayCancelled", todayCancelled);
        request.setAttribute("todayPercentText", percentText);
        request.setAttribute("todayAvgText", avgText);
        request.setAttribute("todayPeakText", peakText);
        request.setAttribute("peakHour", peakHour);
        request.setAttribute("chartLabel", todayTotal + " đơn hôm nay theo từng giờ, cao nhất "
                + peakText + " với " + peakCount + " đơn.");
        request.setAttribute("discrepancies", discrepancies);
        request.setAttribute("updatedAt", AdminMockData.CLOCK.format(now));
        request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
    }

    private static String durationText(int minutes) {
        int hours = minutes / 60;
        int rest = minutes % 60;
        return hours == 0 ? rest + " phút" : hours + " giờ " + rest + " phút";
    }
}

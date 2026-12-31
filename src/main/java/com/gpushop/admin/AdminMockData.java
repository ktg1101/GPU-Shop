package com.gpushop.admin;

import com.gpushop.order.OrderService;
import com.gpushop.order.OrderStatus;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Dữ liệu mẫu tĩnh cho giao diện quản trị; thay bằng service khi nối phần nghiệp vụ. */
public final class AdminMockData {
    static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZONE);
    static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm").withZone(ZONE);
    static final DateTimeFormatter SHORT_DATE_TIME = DateTimeFormatter.ofPattern("dd/MM HH:mm").withZone(ZONE);
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(ZONE);
    /** Mốc dữ liệu mẫu cố định cho toàn bộ admin (mục 12.5); khi nối backend thật sẽ dùng Instant.now(). */
    static final Instant SAMPLE_NOW = LocalDateTime.of(2026, 12, 31, 18, 25).atZone(ZONE).toInstant();
    /** Giờ sau mốc này là "chưa tới" trên biểu đồ mẫu. */
    static final int SAMPLE_NOW_HOUR = 18;
    static final long CURRENT_USER_ID = 1L;

    private AdminMockData() {
    }

    public record Order(long id, String customer, OrderStatus status, Instant createdAt,
                 String recipientName, String recipientPhone, String shippingAddress, String paymentMethod,
                 List<OrderService.OrderLine> lines) {
        public BigDecimal total() {
            return lines.stream()
                    .map(line -> line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        public String totalText() {
            return money(total());
        }

        public String createdAtText() {
            return format(createdAt);
        }

        public String paymentLabel() {
            return "COD".equals(paymentMethod) ? "Thanh toán khi nhận hàng" : paymentMethod;
        }

        public String statusLabel() {
            return AdminMockData.statusLabel(status);
        }

        public String statusTone() {
            return AdminMockData.statusTone(status);
        }

        public boolean canPack() {
            return status == OrderStatus.CONFIRMED;
        }

        public boolean canShip() {
            return status == OrderStatus.PACKING;
        }

        public boolean canComplete() {
            return status == OrderStatus.SHIPPED;
        }

        public boolean canCancel() {
            return status == OrderStatus.CONFIRMED || status == OrderStatus.PACKING;
        }

        public boolean canReturn() {
            return status == OrderStatus.SHIPPED;
        }

        public List<StatusEvent> history() {
            return AdminMockData.history(status, createdAt);
        }

        public String initials() {
            return AdminMockData.initials(customer);
        }

        public String shortCreatedAt() {
            return SHORT_DATE_TIME.format(createdAt);
        }

        /** Số bước đã đi trên tiến trình 5 chấm: Đặt · Xác nhận · Đóng gói · Giao · Hoàn tất. */
        public int progress() {
            return switch (status) {
                case CONFIRMED -> 2;
                case PACKING -> 3;
                case SHIPPED -> 4;
                case COMPLETED -> 5;
                default -> 1;
            };
        }

        public String firstLineSummary() {
            OrderService.OrderLine first = lines.get(0);
            return first.sku() + " ×" + first.quantity();
        }

        public String handleActionLabel() {
            if (canPack()) {
                return "Đóng gói";
            }
            return canShip() ? "Giao hàng" : "Mở";
        }

        public String handleActionPath() {
            long id = this.id();
            if (canPack()) {
                return "/admin/orders/" + id + "/pack";
            }
            if (canShip()) {
                return "/admin/orders/" + id + "/ship";
            }
            return "/admin/orders/" + id;
        }
    }

    public record StatusEvent(String label, String at, String by) {
    }

    public record Product(long id, int version, String sku, String name, String vendor, BigDecimal price, String chip,
                   String brand, int warrantyMonths, int vramGb, String memoryType, int busWidthBit, int tdpW,
                   int psuMinW, int lengthMm, BigDecimal slotWidth, boolean active) {
        public String statusLabel() {
            return active ? "Đang bán" : "Ngừng bán";
        }

        public String statusTone() {
            return active ? "success" : "muted";
        }

        public String markClass() {
            return "NVIDIA".equals(vendor) ? "nvidia" : "amd";
        }

        public String slotText() {
            return slotWidth.stripTrailingZeros().toPlainString();
        }
    }

    public record Stock(long productId, String sku, String name, String vendor, int onHand, int reserved, boolean active) {
        public int available() {
            return onHand - reserved;
        }

        public boolean low() {
            return active && available() <= 3;
        }

        public String markClass() {
            return "NVIDIA".equals(vendor) ? "nvidia" : "amd";
        }
    }

    public record Movement(String at, String type, int delta, Long orderId, String by) {
        public String deltaText() {
            return (delta > 0 ? "+" : "") + delta;
        }
    }

    public record Discrepancy(String sku, String name, int onHand, int ledger) {
    }

    public record UserRow(long id, String username, String email, String role, Instant createdAt, boolean active,
                   boolean self) {
        public String createdText() {
            return format(createdAt);
        }

        public String roleLabel() {
            return switch (role) {
                case "ADMIN" -> "Quản trị viên";
                case "CUSTOMER" -> "Khách hàng";
                default -> role;
            };
        }

        public String statusLabel() {
            return active ? "Đang hoạt động" : "Đã khóa";
        }

        public String statusTone() {
            return active ? "success" : "danger";
        }
    }

    public record ProductForm(String sku, String name, String price, String chip, String brand, String warrantyMonths,
                       String vramGb, String memoryType, String busWidthBit, String tdpW, String psuMinW,
                       String lengthMm, String slotWidth) {
        public static ProductForm blank() {
            return new ProductForm("", "", "", "", "", "", "", "", "", "", "", "", "");
        }

        public static ProductForm from(Product p) {
            return new ProductForm(p.sku(), p.name(), p.price().stripTrailingZeros().toPlainString(), p.chip(),
                    p.brand(), String.valueOf(p.warrantyMonths()), String.valueOf(p.vramGb()), p.memoryType(),
                    String.valueOf(p.busWidthBit()), String.valueOf(p.tdpW()), String.valueOf(p.psuMinW()),
                    String.valueOf(p.lengthMm()), p.slotWidth().stripTrailingZeros().toPlainString());
        }

        public ProductForm withInvalidDemoNumbers() {
            return new ProductForm(sku, name, "0", chip, brand, "-1", "0", memoryType, "0", "0", "0", "0", "0");
        }
    }

    static final List<Product> PRODUCTS = List.of(
            new Product(1, 3, "NV-5080", "GeForce RTX 5080", "NVIDIA", BigDecimal.valueOf(32_990_000),
                    "RTX 5080", "ASUS", 36, 16, "GDDR7", 256, 360, 850, 304, new BigDecimal("2.5"), true),
            new Product(2, 1, "NV-5070", "GeForce RTX 5070", "NVIDIA", BigDecimal.valueOf(17_490_000),
                    "RTX 5070", "MSI", 36, 12, "GDDR7", 192, 250, 650, 242, new BigDecimal("2.0"), true),
            new Product(3, 2, "AMD-9070XT", "Radeon RX 9070 XT", "AMD", BigDecimal.valueOf(18_990_000),
                    "RX 9070 XT", "Gigabyte", 36, 16, "GDDR6", 256, 304, 750, 288, new BigDecimal("2.5"), true),
            new Product(4, 5, "NV-5090", "GeForce RTX 5090", "NVIDIA", BigDecimal.valueOf(69_990_000),
                    "RTX 5090", "ASUS", 36, 32, "GDDR7", 512, 575, 1000, 304, new BigDecimal("2.0"), true),
            new Product(5, 4, "NV-5070TI", "GeForce RTX 5070 Ti", "NVIDIA", BigDecimal.valueOf(24_490_000),
                    "RTX 5070 Ti", "MSI", 36, 16, "GDDR7", 256, 300, 750, 300, new BigDecimal("2.5"), true),
            new Product(6, 1, "AMD-9070", "Radeon RX 9070", "AMD", BigDecimal.valueOf(16_490_000),
                    "RX 9070", "Gigabyte", 36, 16, "GDDR6", 256, 220, 650, 280, new BigDecimal("2.5"), true),
            new Product(7, 2, "AMD-9060XT", "Radeon RX 9060 XT 16GB", "AMD", BigDecimal.valueOf(10_990_000),
                    "RX 9060 XT", "ASUS", 36, 16, "GDDR6", 128, 160, 450, 250, new BigDecimal("2.0"), true),
            new Product(8, 6, "AMD-7900XTX", "Radeon RX 7900 XTX", "AMD", BigDecimal.valueOf(26_990_000),
                    "RX 7900 XTX", "MSI", 36, 24, "GDDR6", 384, 355, 800, 287, new BigDecimal("2.5"), false));

    static final List<Stock> STOCKS = List.of(
            new Stock(1, "NV-5080", "GeForce RTX 5080", "NVIDIA", 5, 1, true),
            new Stock(2, "NV-5070", "GeForce RTX 5070", "NVIDIA", 10, 0, true),
            new Stock(3, "AMD-9070XT", "Radeon RX 9070 XT", "AMD", 3, 2, true),
            new Stock(4, "NV-5090", "GeForce RTX 5090", "NVIDIA", 2, 0, true),
            new Stock(5, "NV-5070TI", "GeForce RTX 5070 Ti", "NVIDIA", 4, 1, true),
            new Stock(6, "AMD-9070", "Radeon RX 9070", "AMD", 6, 0, true),
            new Stock(7, "AMD-9060XT", "Radeon RX 9060 XT 16GB", "AMD", 0, 0, true),
            new Stock(8, "AMD-7900XTX", "Radeon RX 7900 XTX", "AMD", 2, 0, false));

    static final List<Order> ORDERS = List.of(
            order(1001, "Nguyễn Văn An", OrderStatus.CONFIRMED, at(2026, 12, 31, 16, 46),
                    "NV-5070TI", 1),
            order(1002, "Trần Thị Bích Ngọc", OrderStatus.SHIPPED, at(2026, 12, 29, 9, 15),
                    "NV-5090", 1),
            order(1003, "Lê Minh Quân", OrderStatus.PACKING, at(2026, 12, 30, 14, 20),
                    "NV-5080", 1),
            order(1004, "Phạm Thu Hà", OrderStatus.COMPLETED, at(2026, 12, 26, 10, 5),
                    "AMD-9070XT", 2),
            order(1005, "Vũ Quốc Huy", OrderStatus.CANCELLED, at(2026, 12, 27, 11, 30),
                    "NV-5070", 1),
            order(1006, "Đỗ Thị Lan", OrderStatus.RETURNED, at(2026, 12, 25, 15, 10),
                    "AMD-9060XT", 1),
            order(1007, "Ngô Minh Tuấn", OrderStatus.CONFIRMED, at(2026, 12, 30, 8, 10),
                    "AMD-9070XT", 1),
            order(1008, "Bùi Thanh Mai", OrderStatus.PACKING, at(2026, 12, 31, 9, 30),
                    "AMD-9060XT", 2),
            order(1009, "Hoàng Văn Nam", OrderStatus.PACKING, at(2026, 12, 31, 10, 45),
                    "NV-5090", 1),
            order(1010, "Đặng Thị Hồng", OrderStatus.CONFIRMED, at(2026, 12, 31, 11, 20),
                    "AMD-9070", 1),
            order(1011, "Trịnh Quang Hải", OrderStatus.SHIPPED, at(2026, 12, 28, 13, 40),
                    "NV-5070TI", 1),
            order(1012, "Lý Thị Ngọc", OrderStatus.CONFIRMED, at(2026, 12, 29, 16, 0),
                    "NV-5070", 1),
            order(1013, "Dương Minh Khoa", OrderStatus.COMPLETED, at(2026, 12, 24, 9, 50),
                    "NV-5080", 1),
            order(1014, "Phan Thị Thảo", OrderStatus.CANCELLED, at(2026, 12, 28, 17, 25),
                    "AMD-9060XT", 1),
            order(1015, "Cao Văn Phúc", OrderStatus.RETURNED, at(2026, 12, 23, 14, 15),
                    "AMD-9070XT", 1),
            order(1016, "Mai Thị Hạnh", OrderStatus.CONFIRMED, at(2026, 12, 31, 12, 5),
                    "AMD-9060XT", 1),
            order(1017, "Tạ Đình Trọng", OrderStatus.COMPLETED, at(2026, 12, 22, 8, 35),
                    "AMD-9070XT", 1),
            order(1018, "Hồ Thị Kim", OrderStatus.SHIPPED, at(2026, 12, 30, 17, 0),
                    "NV-5080", 1),
            order(1019, "Nguyễn Hữu Tài", OrderStatus.COMPLETED, at(2026, 12, 21, 10, 10),
                    "NV-5070", 1),
            order(1020, "Trần Văn Bình", OrderStatus.CANCELLED, at(2026, 12, 20, 15, 45),
                    "NV-5080", 1),
            order(1021, "Lê Thị Hương", OrderStatus.PACKING, at(2026, 12, 31, 13, 15),
                    "AMD-9060XT", 2),
            order(1022, "Võ Minh Đức", OrderStatus.COMPLETED, at(2026, 12, 19, 11, 25),
                    "AMD-7900XTX", 1));

    static final List<Movement> MOVEMENTS = List.of(
            new Movement("31/12/2026 16:20", "Nhập", 5, null, "admin"),
            new Movement("30/12/2026 09:10", "Bán", -1, 1002L, "admin"),
            new Movement("30/12/2026 08:05", "Điều chỉnh", -1, null, "admin"),
            new Movement("29/12/2026 17:45", "Hoàn", 1, 1006L, "admin"),
            new Movement("29/12/2026 10:00", "Nhập", 10, null, "admin"),
            new Movement("28/12/2026 14:30", "Bán", -2, 1004L, "admin"),
            new Movement("27/12/2026 12:00", "Điều chỉnh", 1, null, "admin"),
            new Movement("26/12/2026 11:00", "Nhập", 8, null, "admin"));

    static final List<UserRow> USERS = List.of(
            new UserRow(1, "admin", "admin@gpushop.vn", "ADMIN", at(2026, 12, 1, 8, 0), true, true),
            new UserRow(2, "an.nguyen", "an.nguyen@example.com", "CUSTOMER", at(2026, 12, 20, 10, 15), true, false),
            new UserRow(3, "bichngoc.tran", "bichngoc.tran@example.com", "CUSTOMER",
                    at(2026, 12, 21, 11, 30), true, false),
            new UserRow(4, "quan.le", "quan.le@example.com", "CUSTOMER", at(2026, 12, 22, 9, 5), false, false),
            new UserRow(5, "hoa.pham", "hoa.pham@example.com", "CUSTOMER", at(2026, 12, 23, 15, 40), false, false));

    static final List<Discrepancy> DISCREPANCIES = List.of(
            new Discrepancy("NV-5070TI", "GeForce RTX 5070 Ti", 4, 5),
            new Discrepancy("AMD-9060XT", "Radeon RX 9060 XT 16GB", 0, 1));

    static Instant at(int year, int month, int day, int hour, int minute) {
        return LocalDateTime.of(year, month, day, hour, minute).atZone(ZONE).toInstant();
    }

    static String format(Instant instant) {
        return DATE_TIME.format(instant);
    }

    static String clock() {
        return CLOCK.format(SAMPLE_NOW);
    }

    static String money(BigDecimal value) {
        return String.format(Locale.US, "%,d", value.longValueExact()).replace(',', '.') + " ₫";
    }

    static String statusLabel(OrderStatus status) {
        return switch (status) {
            case CONFIRMED -> "Chờ đóng gói";
            case PACKING -> "Đang đóng gói";
            case SHIPPED -> "Đang giao";
            case COMPLETED -> "Hoàn tất";
            case CANCELLED -> "Đã hủy";
            case RETURNED -> "Đã hoàn hàng";
            default -> status.name();
        };
    }

    static String statusTone(OrderStatus status) {
        return switch (status) {
            case CONFIRMED, PACKING -> "warning";
            case SHIPPED -> "info";
            case COMPLETED -> "success";
            case CANCELLED, RETURNED -> "danger";
            default -> "warning";
        };
    }

    static List<StatusEvent> history(OrderStatus status, Instant createdAt) {
        List<StatusEvent> events = new ArrayList<>();
        events.add(new StatusEvent(statusLabel(OrderStatus.CONFIRMED), format(createdAt), "Hệ thống"));
        return switch (status) {
            case CONFIRMED -> List.copyOf(events);
            case PACKING -> {
                events.add(new StatusEvent("Đang đóng gói", format(createdAt.plus(Duration.ofHours(2))),
                        "Quản trị viên"));
                yield List.copyOf(events);
            }
            case SHIPPED -> {
                events.add(new StatusEvent("Đang đóng gói", format(createdAt.plus(Duration.ofHours(2))),
                        "Quản trị viên"));
                events.add(new StatusEvent("Đang giao", format(createdAt.plus(Duration.ofDays(1))),
                        "Quản trị viên"));
                yield List.copyOf(events);
            }
            case COMPLETED -> {
                events.add(new StatusEvent("Đang đóng gói", format(createdAt.plus(Duration.ofHours(2))),
                        "Quản trị viên"));
                events.add(new StatusEvent("Đang giao", format(createdAt.plus(Duration.ofDays(1))),
                        "Quản trị viên"));
                events.add(new StatusEvent("Hoàn tất", format(createdAt.plus(Duration.ofDays(3))),
                        "Quản trị viên"));
                yield List.copyOf(events);
            }
            case CANCELLED -> {
                events.add(new StatusEvent("Đã hủy", format(createdAt.plus(Duration.ofMinutes(30))),
                        "Quản trị viên"));
                yield List.copyOf(events);
            }
            case RETURNED -> {
                events.add(new StatusEvent("Đang đóng gói", format(createdAt.plus(Duration.ofHours(2))),
                        "Quản trị viên"));
                events.add(new StatusEvent("Đang giao", format(createdAt.plus(Duration.ofDays(1))),
                        "Quản trị viên"));
                events.add(new StatusEvent("Đã hoàn hàng", format(createdAt.plus(Duration.ofDays(3))),
                        "Quản trị viên"));
                yield List.copyOf(events);
            }
            default -> List.copyOf(events);
        };
    }

    static Optional<Product> findProduct(String sku) {
        return PRODUCTS.stream().filter(p -> p.sku().equals(sku)).findFirst();
    }

    static Optional<Stock> findStock(String sku) {
        return STOCKS.stream().filter(s -> s.sku().equals(sku)).findFirst();
    }

    static Optional<Order> findOrder(long id) {
        return ORDERS.stream().filter(o -> o.id() == id).findFirst();
    }

    static Optional<UserRow> findUser(long id) {
        return USERS.stream().filter(u -> u.id() == id).findFirst();
    }

    private static Order order(long id, String customer, OrderStatus status, Instant createdAt, Object... skuQty) {
        List<OrderService.OrderLine> lines = new ArrayList<>();
        for (int i = 0; i < skuQty.length; i += 2) {
            Product product = findProduct(String.valueOf(skuQty[i])).orElseThrow();
            int quantity = Integer.parseInt(String.valueOf(skuQty[i + 1]));
            lines.add(new OrderService.OrderLine(product.id(), product.sku(), product.name(), product.price(),
                    quantity));
        }
        String phone = switch ((int) id) {
            case 1001 -> "0901234567";
            case 1002 -> "0912345678";
            default -> String.format("09%08d", id);
        };
        String address = switch ((int) id) {
            case 1001 -> "12 Lê Lợi, Phường Bến Nghé, TP. Hồ Chí Minh";
            case 1002 -> "45 Nguyễn Huệ, Phường Sài Gòn, TP. Hồ Chí Minh";
            default -> "123 Đường Mẫu, TP. Hồ Chí Minh";
        };
        return new Order(id, customer, status, createdAt, customer, phone, address, "COD", List.copyOf(lines));
    }

    /** Một cột giờ trên biểu đồ chấm 24 giờ của Tổng quan (dữ liệu mẫu). */
    public record HourBucket(int hour, int completed, int shipping, int waiting, int cancelled) {
        public int count() {
            return completed + shipping + waiting + cancelled;
        }

        public boolean isEmpty() {
            return count() == 0;
        }

        public String label() {
            return String.format("%02d:00", hour);
        }

        public String tip() {
            return count() + " đơn · " + label();
        }

        /** Nhãn phi màu cho trình đọc màn hình: "09:00 — 8 đơn: 5 hoàn tất, 1 đang giao, 2 chờ đóng gói". */
        public String summaryLabel() {
            if (isEmpty()) {
                return label() + " — 0 đơn";
            }
            List<String> parts = new ArrayList<>();
            if (completed > 0) {
                parts.add(completed + " hoàn tất");
            }
            if (shipping > 0) {
                parts.add(shipping + " đang giao");
            }
            if (waiting > 0) {
                parts.add(waiting + " chờ đóng gói");
            }
            if (cancelled > 0) {
                parts.add(cancelled + " hủy hoặc hoàn");
            }
            return label() + " — " + count() + " đơn: " + String.join(", ", parts);
        }

        /** Căn nhãn nổi theo cột để không tràn ngang ở hai mép biểu đồ. */
        public String tipAlign() {
            if (hour <= 2) {
                return "tip-left";
            }
            return hour >= 21 ? "tip-right" : "";
        }
    }

    /** 42 đơn mẫu hôm nay: 28 hoàn tất, 11 đang xử lý (5 đang giao, 6 chờ/đóng gói), 3 hủy/hoàn. */
    static final List<HourBucket> TODAY_HOURS = List.of(
            new HourBucket(0, 1, 0, 0, 0),
            new HourBucket(1, 0, 0, 0, 0),
            new HourBucket(2, 0, 0, 0, 0),
            new HourBucket(3, 0, 0, 0, 0),
            new HourBucket(4, 1, 0, 0, 0),
            new HourBucket(5, 0, 0, 0, 1),
            new HourBucket(6, 2, 0, 0, 0),
            new HourBucket(7, 1, 0, 1, 0),
            new HourBucket(8, 3, 1, 0, 0),
            new HourBucket(9, 5, 1, 2, 0),
            new HourBucket(10, 4, 1, 1, 0),
            new HourBucket(11, 3, 0, 1, 0),
            new HourBucket(12, 2, 0, 0, 1),
            new HourBucket(13, 1, 1, 0, 0),
            new HourBucket(14, 2, 0, 0, 0),
            new HourBucket(15, 1, 0, 1, 0),
            new HourBucket(16, 1, 1, 0, 0),
            new HourBucket(17, 0, 0, 0, 1),
            new HourBucket(18, 1, 0, 0, 0),
            new HourBucket(19, 0, 0, 0, 0),
            new HourBucket(20, 0, 0, 0, 0),
            new HourBucket(21, 0, 0, 0, 0),
            new HourBucket(22, 0, 0, 0, 0),
            new HourBucket(23, 0, 0, 0, 0));

    static List<HourBucket> emptyHours() {
        List<HourBucket> hours = new ArrayList<>();
        for (int hour = 0; hour < 24; hour++) {
            hours.add(new HourBucket(hour, 0, 0, 0, 0));
        }
        return List.copyOf(hours);
    }

    /** Thời gian xử lý mẫu (tạo → hoàn tất) của một đơn hoàn tất trong giờ h; trung bình 252 phút. */
    static int handlingMinutes(int hour) {
        return 253 + ((hour * 53) % 97) - 48;
    }

    static String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase(Locale.ROOT);
        }
        String first = parts[parts.length - 2].substring(0, 1);
        String last = parts[parts.length - 1].substring(0, 1);
        return (first + last).toUpperCase(Locale.ROOT);
    }

    static String waitText(Instant createdAt, Instant now) {
        Duration waited = Duration.between(createdAt, now);
        if (waited.isNegative() || waited.toMinutes() < 1) {
            return "vừa xong";
        }
        long days = waited.toDays();
        long hours = waited.toHoursPart();
        long minutes = waited.toMinutesPart();
        if (days > 0) {
            return days + " ngày " + hours + " giờ";
        }
        if (hours > 0) {
            return hours + " giờ " + minutes + " phút";
        }
        return minutes + " phút";
    }

    static String dateLine(Instant now) {
        String weekday = switch (now.atZone(ZONE).getDayOfWeek()) {
            case MONDAY -> "Thứ Hai";
            case TUESDAY -> "Thứ Ba";
            case WEDNESDAY -> "Thứ Tư";
            case THURSDAY -> "Thứ Năm";
            case FRIDAY -> "Thứ Sáu";
            case SATURDAY -> "Thứ Bảy";
            case SUNDAY -> "Chủ nhật";
        };
        return weekday + ", " + DATE.format(now);
    }
}

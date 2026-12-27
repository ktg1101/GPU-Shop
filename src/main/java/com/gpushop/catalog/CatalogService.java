package com.gpushop.catalog;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/** Tạm trả dữ liệu mẫu (giá minh hoạ). Khi có DataSource, thay bằng ProductRepository. */
public final class CatalogService {
    private static final List<ProductCard> SAMPLE = List.of(
            card("NV-5090", "NVIDIA", "GeForce RTX 5090", 32, "GDDR7", 575, 69_990_000),
            card("NV-5080", "NVIDIA", "GeForce RTX 5080", 16, "GDDR7", 360, 32_990_000),
            card("NV-5070TI", "NVIDIA", "GeForce RTX 5070 Ti", 16, "GDDR7", 300, 24_490_000),
            card("NV-5070", "NVIDIA", "GeForce RTX 5070", 12, "GDDR7", 250, 17_490_000),
            card("AMD-9070XT", "AMD", "Radeon RX 9070 XT", 16, "GDDR6", 304, 18_990_000),
            card("AMD-9070", "AMD", "Radeon RX 9070", 16, "GDDR6", 220, 16_490_000),
            card("AMD-9060XT", "AMD", "Radeon RX 9060 XT 16GB", 16, "GDDR6", 160, 10_990_000),
            card("AMD-7900XTX", "AMD", "Radeon RX 7900 XTX", 24, "GDDR6", 355, 26_990_000));

    /** brand và keyword có thể null hoặc rỗng (không lọc). */
    public List<ProductCard> find(String brand, String keyword) {
        String b = brand == null ? "" : brand.trim();
        String q = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return SAMPLE.stream()
                .filter(p -> b.isEmpty() || p.brand().equalsIgnoreCase(b))
                .filter(p -> p.name().toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    private static ProductCard card(String sku, String brand, String name, int vram, String type,
                                    int watt, long price) {
        return new ProductCard(sku, brand, name, vram, type, watt, BigDecimal.valueOf(price));
    }
}

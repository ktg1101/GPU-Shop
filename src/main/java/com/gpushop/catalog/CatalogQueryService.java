package com.gpushop.catalog;

import com.gpushop.common.Page;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

/** Luồng B: phần đọc. */
public interface CatalogQueryService {
    /** Trường null nghĩa là không lọc. */
    record ProductFilter(String vendor, String keyword, Integer minVramGb, int page, int size) {
    }

    record ProductSummary(long id, String sku, String vendor, String name, int vramGb, String memoryType,
                          int tdpW, BigDecimal price) {
    }

    record ProductDetail(ProductSummary summary, String brand, String chip, int psuMinW, int lengthMm,
                         BigDecimal slotWidth, int warrantyMonths, int available) {
    }

    /** Giá và tên hiện hành, chụp vào order_items khi đặt đơn. */
    record ProductSnapshot(long id, String sku, String name, BigDecimal price, boolean active) {
    }

    Page<ProductSummary> search(ProductFilter filter) throws SQLException;

    Optional<ProductDetail> findBySku(String sku) throws SQLException;

    /** Dùng trong transaction của checkout. */
    Map<Long, ProductSnapshot> snapshots(Connection connection, Collection<Long> productIds) throws SQLException;
}

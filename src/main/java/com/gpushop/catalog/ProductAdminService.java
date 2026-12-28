package com.gpushop.catalog;

import java.math.BigDecimal;
import java.sql.SQLException;

/** Luồng B: phần quản trị. */
public interface ProductAdminService {
    record ProductDraft(String sku, String name, BigDecimal price, int chipId, int brandId, int warrantyMonths,
                        int vramGb, String memoryType, int busWidthBit, int tdpW, int psuMinW, int lengthMm,
                        BigDecimal slotWidth) {
    }

    /** Ghi products, gpu_specs và dòng inventory trong một transaction. */
    long create(ProductDraft draft) throws SQLException;

    /** Ném ConflictException khi expectedVersion đã cũ. */
    void update(long productId, int expectedVersion, ProductDraft draft) throws SQLException;

    void setActive(long productId, int expectedVersion, boolean active) throws SQLException;
}

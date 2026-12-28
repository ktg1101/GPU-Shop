package com.gpushop.catalog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public final class ProductRepository {
    private static final String DETAIL_BY_SKU = """
            SELECT p.id, p.sku, v.name AS vendor, p.name, s.vram_gb, s.memory_type, s.tdp_w, p.price,
                   b.name AS brand, c.model AS chip, s.psu_min_w, s.length_mm, s.slot_width, p.warranty_months,
                   COALESCE(i.on_hand - i.reserved, 0) AS available
            FROM products p
            JOIN gpu_chips c ON c.id = p.chip_id
            JOIN chip_vendors v ON v.id = c.vendor_id
            JOIN brands b ON b.id = p.brand_id
            JOIN gpu_specs s ON s.product_id = p.id
            LEFT JOIN inventory i ON i.product_id = p.id
            WHERE p.sku = ? AND p.active
            """;

    /** Sản phẩm đã ngừng bán được coi như không tồn tại. */
    public Optional<CatalogQueryService.ProductDetail> findBySku(Connection connection, String sku)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DETAIL_BY_SKU)) {
            statement.setString(1, sku);
            try (ResultSet row = statement.executeQuery()) {
                if (!row.next()) {
                    return Optional.empty();
                }
                var summary = new CatalogQueryService.ProductSummary(row.getLong("id"), row.getString("sku"),
                        row.getString("vendor"), row.getString("name"), row.getInt("vram_gb"),
                        row.getString("memory_type"), row.getInt("tdp_w"), row.getBigDecimal("price"));
                return Optional.of(new CatalogQueryService.ProductDetail(summary, row.getString("brand"),
                        row.getString("chip"), row.getInt("psu_min_w"), row.getInt("length_mm"),
                        row.getBigDecimal("slot_width"), row.getInt("warranty_months"), row.getInt("available")));
            }
        }
    }
}

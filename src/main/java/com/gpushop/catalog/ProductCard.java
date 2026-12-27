package com.gpushop.catalog;

import java.math.BigDecimal;

/** Dữ liệu hiển thị một sản phẩm trên trang chủ. */
public record ProductCard(String sku, String brand, String name, int vramGb, String memoryType,
                          int powerWatt, BigDecimal price) {
    public String getSku() { return sku; }
    public String getBrand() { return brand; }
    public String getName() { return name; }
    public int getVramGb() { return vramGb; }
    public String getMemoryType() { return memoryType; }
    public int getPowerWatt() { return powerWatt; }
    public BigDecimal getPrice() { return price; }
}

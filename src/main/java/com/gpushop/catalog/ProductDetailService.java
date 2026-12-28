package com.gpushop.catalog;

import com.gpushop.common.db.TransactionManager;
import java.sql.SQLException;
import java.util.Optional;

public final class ProductDetailService {
    private final TransactionManager transactions;
    private final ProductRepository products;

    public ProductDetailService(TransactionManager transactions, ProductRepository products) {
        this.transactions = transactions;
        this.products = products;
    }

    public Optional<CatalogQueryService.ProductDetail> findBySku(String sku) throws SQLException {
        return transactions.inTransaction(connection -> products.findBySku(connection, sku));
    }
}

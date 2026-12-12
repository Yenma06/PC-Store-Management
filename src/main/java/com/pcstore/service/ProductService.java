package com.pcstore.service;

import com.pcstore.dao.ProductDAO;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * M2 owns product validation and business rules.
 * Other modules may call the read-only query methods in this service;
 * they should not call ProductDAO directly.
 */
public class ProductService {
    private final ProductDAO productDAO = new ProductDAO();

    /** Returns a small storefront-ready list; does not load the full catalogue. */
    public List<Map<String, Object>> featuredProducts(int limit) throws SQLException {
        return productDAO.findFeatured(limit);
    }
}

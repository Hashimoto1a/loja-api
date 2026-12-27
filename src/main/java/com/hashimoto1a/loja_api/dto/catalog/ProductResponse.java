package com.hashimoto1a.loja_api.dto.catalog;

import com.hashimoto1a.loja_api.model.Product;

import java.math.BigDecimal;

public record ProductResponse(Long id, Long categoryId, String categoryName, String name,
                              String description, BigDecimal price, int stockQuantity, boolean active) {
    public static ProductResponse from(Product p){
        return new ProductResponse(p.getId(), p.getCategory().getId(), p.getCategory().getName(),
                p.getName(), p.getDescription(), p.getPrice(), p.getStockQuantity(), p.isActive());
    }
}

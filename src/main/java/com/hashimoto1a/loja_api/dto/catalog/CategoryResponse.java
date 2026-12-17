package com.hashimoto1a.loja_api.dto.catalog;

import com.hashimoto1a.loja_api.model.Category;

public record CategoryResponse(Long id, String name) {

    public static CategoryResponse from(Category c){
        return new CategoryResponse(c.getId(), c.getName());
    }
}

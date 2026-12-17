package com.hashimoto1a.loja_api.repository.specification;

import com.hashimoto1a.loja_api.model.Product;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public class ProductSpecs {

    private ProductSpecs() {
    }

    public static Specification<Product> active(){
        return (root, query, cb) -> cb.isTrue(root.get("active"));
    }

    public static Specification<Product> inCategory(Long categoryId){
        return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Product> nameContains(String name){
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"  );
    }
}

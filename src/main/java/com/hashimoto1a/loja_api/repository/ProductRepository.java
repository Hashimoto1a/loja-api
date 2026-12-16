package com.hashimoto1a.loja_api.repository;

import com.hashimoto1a.loja_api.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}

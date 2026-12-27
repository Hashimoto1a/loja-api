package com.hashimoto1a.loja_api.services.catalog;

import com.hashimoto1a.loja_api.common.PageResponse;
import com.hashimoto1a.loja_api.dto.catalog.ProductRequest;
import com.hashimoto1a.loja_api.dto.catalog.ProductResponse;
import com.hashimoto1a.loja_api.exceptions.catalog.ResourceNotFoundException;
import com.hashimoto1a.loja_api.model.Product;
import com.hashimoto1a.loja_api.repository.CategoryRepository;
import com.hashimoto1a.loja_api.repository.ProductRepository;
import com.hashimoto1a.loja_api.repository.specification.ProductSpecs;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.hashimoto1a.loja_api.model.Category;


@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository products;
    private final CategoryRepository categories;

    public ProductService(ProductRepository products, CategoryRepository categories){
        this.products = products;
        this.categories = categories;
    }
    public PageResponse<ProductResponse> search(Long categoryId, String name, Pageable pageable){
        Specification<Product> spec = ProductSpecs.active();
        if (categoryId != null){
            spec = spec.and(ProductSpecs.inCategory(categoryId));
        }
        if (name != null && !name.isBlank()){
            spec = spec.and(ProductSpecs.nameContains(name.trim()));
        }
        return PageResponse.from(products.findAll(spec, pageable).map(ProductResponse::from));
    }

    public ProductResponse findById(Long id){
        return ProductResponse.from(findActive(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request){
        Product product = new Product(findCategory(request.categoryId()), request.name().trim(),
                  request.price(), request.stockQuantity(), request.description());
        return ProductResponse.from(products.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request){
        Product product = findActive(id);
        product.setCategory(findCategory(request.categoryId()));
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        return ProductResponse.from(product);
    }

    @Transactional
    public void delete(Long id){
        findActive(id).setActive(false);
    }

    private Product findActive(Long id){
        return products.findById(id).filter(Product::isActive).orElseThrow(
                () -> new ResourceNotFoundException("Product not found"));
    }

    private Category findCategory(Long id){
        return categories.findById(id).orElseThrow(() -> new ResourceNotFoundException("Catego)"));
    }
}

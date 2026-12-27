package com.hashimoto1a.loja_api.services.catalog;

import com.hashimoto1a.loja_api.dto.catalog.CategoryRequest;
import com.hashimoto1a.loja_api.dto.catalog.CategoryResponse;
import com.hashimoto1a.loja_api.exceptions.catalog.ConflictException;
import com.hashimoto1a.loja_api.exceptions.catalog.ResourceNotFoundException;
import com.hashimoto1a.loja_api.model.Category;
import com.hashimoto1a.loja_api.repository.CategoryRepository;
import com.hashimoto1a.loja_api.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categories;
    private final ProductRepository products;

    public CategoryService(CategoryRepository categories, ProductRepository products){
        this.categories = categories;
        this.products = products;
    }

    public List<CategoryResponse> findAll(){
        return categories.findAll(Sort.by("name")).stream().map(CategoryResponse::from).toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request){
        String name = request.name().trim();
        if(categories.existsByNameIgnoreCase(name)){
            throw new ConflictException("A category with this name already exists");
        }
        return CategoryResponse.from(categories.save(new Category(name)));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request){
        Category category = categories.findById(id).
                orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        String name = request.name().trim();
        if(!category.getName().equalsIgnoreCase(name) && categories.existsByNameIgnoreCase(name)){
            throw new ConflictException("A category with this name already exists");
        }
        category.setName(name);
        return CategoryResponse.from(category);
    }

    @Transactional
    public void delete(Long id){
        if(!categories.existsById(id)){
            throw new ResourceNotFoundException("Category not found");
        }
        if(products.existsByCategoryId(id)){
            throw new ConflictException("The category has products and cannot be deleted");
        }
        categories.deleteById(id);
    }

}

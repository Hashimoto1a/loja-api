package com.hashimoto1a.loja_api.controllers.catalog;


import com.hashimoto1a.loja_api.common.PageResponse;
import com.hashimoto1a.loja_api.dto.catalog.ProductRequest;
import com.hashimoto1a.loja_api.dto.catalog.ProductResponse;
import com.hashimoto1a.loja_api.services.catalog.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<ProductResponse> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String name,
            @PageableDefault(size = 20, sort = "name")Pageable pageable){
        return service.search(categoryId, name, pageable);
    }

    @GetMapping("{id}")
    public ProductResponse get(@PathVariable Long id){
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody ProductRequest request){
        return service.create(request);
    }

    @PutMapping("{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request){
        return service.update(id, request);
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id){
        service.delete(id);
    }
}

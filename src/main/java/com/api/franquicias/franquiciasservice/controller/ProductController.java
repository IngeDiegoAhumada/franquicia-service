package com.api.franquicias.franquiciasservice.controller;

import com.api.franquicias.franquiciasservice.api.dto.CreateProductRequest;
import com.api.franquicias.franquiciasservice.api.dto.UpdateProductNameRequest;
import com.api.franquicias.franquiciasservice.domain.Product;
import com.api.franquicias.franquiciasservice.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;

@RestController
@RequestMapping("/api/v1")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping("/products")
    public Mono<ResponseEntity<Product>> create(
            @Valid @RequestBody CreateProductRequest request) {
        Product product = Product.builder()
                .franchiseId(request.franchiseId())
                .branchId(request.branchId())
                .name(request.name())
                .description(request.description())
                .stock(request.stock())
                .price(request.price())
                .status("ACTIVE")
                .build();

        return productService.create(product)
                .map(created -> {
                    URI location = UriComponentsBuilder
                            .fromPath("/api/v1/branches/{branchId}/products/{productId}")
                            .buildAndExpand(created.getBranchId(), created.getId())
                            .toUri();

                    return ResponseEntity.created(location).body(created);
                });
    }

    @GetMapping("/branches/{branchId}/products")
    public Flux<Product> findByBranchId(@PathVariable String branchId) {
        return productService.findByBranchId(branchId);
    }

    @GetMapping("/franchises/{franchiseId}/products")
    public Flux<Product> findByFranchiseId(@PathVariable String franchiseId) {
        return productService.findByFranchiseId(franchiseId);
    }

    @GetMapping("/branches/{branchId}/products/{productId}")
    public Mono<ResponseEntity<Product>> findById(
            @PathVariable String branchId,
            @PathVariable String productId) {
        return productService.findById(branchId, productId)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/branches/{branchId}/products/{productId}")
    public Mono<ResponseEntity<Void>> delete(
            @PathVariable String branchId,
            @PathVariable String productId) {
        return productService.deleteById(branchId, productId)
                .thenReturn(ResponseEntity.noContent().build());
    }

    @PatchMapping("/branches/{branchId}/products/{productId}")
    public Mono<ResponseEntity<Product>> updateName(
            @PathVariable String branchId,
            @PathVariable String productId,
            @Valid @RequestBody UpdateProductNameRequest request) {
        return productService.updateName(branchId, productId, request.name())
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
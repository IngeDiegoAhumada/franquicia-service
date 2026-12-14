package com.api.franquicias.franquiciasservice.service;

import com.api.franquicias.franquiciasservice.domain.Product;
import com.api.franquicias.franquiciasservice.repository.ProductRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final BranchService branchService;

    public ProductService(
            ProductRepository productRepository,
            BranchService branchService) {
        this.productRepository = productRepository;
        this.branchService = branchService;
    }

    public Mono<Product> create(Product product) {
        return branchService.findById(product.getFranchiseId(), product.getBranchId())
                .flatMap(branch -> {
                    Product productToSave = Product.builder()
                            .id(product.getId() == null || product.getId().isBlank()
                                    ? UUID.randomUUID().toString()
                                    : product.getId())
                            .franchiseId(branch.getFranchiseId())
                            .branchId(branch.getId())
                            .name(product.getName())
                            .description(product.getDescription())
                            .stock(product.getStock())
                            .price(product.getPrice())
                            .status(product.getStatus())
                            .build();

                    return productRepository.save(productToSave);
                });
    }

    public Mono<Product> findById(String branchId, String productId) {
        return productRepository.findById(branchId, productId);
    }

    public Flux<Product> findByBranchId(String branchId) {
        return productRepository.findByBranchId(branchId);
    }

    public Flux<Product> findByFranchiseId(String franchiseId) {
        return productRepository.findByFranchiseId(franchiseId);
    }

    public Mono<Void> deleteById(String branchId, String productId) {
        return productRepository.deleteById(branchId, productId);
    }

    public Mono<Product> updateName(String branchId, String productId, String name) {
        return productRepository.findById(branchId, productId)
                .flatMap(product -> productRepository.save(Product.builder()
                        .id(product.getId())
                        .franchiseId(product.getFranchiseId())
                        .branchId(product.getBranchId())
                        .name(name)
                        .description(product.getDescription())
                        .stock(product.getStock())
                        .price(product.getPrice())
                        .status(product.getStatus())
                        .build()));
    }
}
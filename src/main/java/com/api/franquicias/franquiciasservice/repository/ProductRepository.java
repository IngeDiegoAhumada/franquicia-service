package com.api.franquicias.franquiciasservice.repository;

import com.api.franquicias.franquiciasservice.domain.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductRepository {

    Mono<Product> save(Product product);

    Mono<Product> findById(String branchId, String productId);

    Flux<Product> findByBranchId(String branchId);

    Flux<Product> findByFranchiseId(String franchiseId);

    Mono<Void> deleteById(String branchId, String productId);
}
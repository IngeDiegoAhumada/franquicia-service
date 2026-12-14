package com.api.franquicias.franquiciasservice.repository;

import com.api.franquicias.franquiciasservice.domain.Franchise;
import reactor.core.publisher.Mono;

public interface FranchiseRepository {

    Mono<Franchise> save(Franchise franchise);

    Mono<Franchise> findById(String franchiseId);

    Mono<Franchise> updateName(String franchiseId, String name);
}
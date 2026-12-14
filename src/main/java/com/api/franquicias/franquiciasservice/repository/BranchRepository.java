package com.api.franquicias.franquiciasservice.repository;

import com.api.franquicias.franquiciasservice.domain.Branch;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BranchRepository {

    Mono<Branch> save(Branch branch);

    Mono<Branch> findById(String franchiseId, String branchId);

    Flux<Branch> findByFranchiseId(String franchiseId);

    Mono<Branch> updateName(String franchiseId, String branchId, String name);
}
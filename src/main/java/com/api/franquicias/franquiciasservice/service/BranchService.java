package com.api.franquicias.franquiciasservice.service;

import com.api.franquicias.franquiciasservice.domain.Branch;
import com.api.franquicias.franquiciasservice.repository.BranchRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
public class BranchService {

    private final BranchRepository branchRepository;
    private final FranchiseService franchiseService;

    public BranchService(
            BranchRepository branchRepository,
            FranchiseService franchiseService) {
        this.branchRepository = branchRepository;
        this.franchiseService = franchiseService;
    }

    public Mono<Branch> create(String franchiseId, String name) {
        return franchiseService.findById(franchiseId)
                .flatMap(franchise -> branchRepository.save(Branch.builder()
                        .id(UUID.randomUUID().toString())
                        .franchiseId(franchise.getId())
                        .name(name)
                        .build()));
    }

    public Mono<Branch> findById(String franchiseId, String branchId) {
        return branchRepository.findById(franchiseId, branchId);
    }

    public Flux<Branch> findByFranchiseId(String franchiseId) {
        return branchRepository.findByFranchiseId(franchiseId);
    }

    public Mono<Branch> updateName(String franchiseId, String branchId, String name) {
        return branchRepository.updateName(franchiseId, branchId, name);
    }
}
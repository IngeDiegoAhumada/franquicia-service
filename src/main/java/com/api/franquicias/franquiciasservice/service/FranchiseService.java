package com.api.franquicias.franquiciasservice.service;

import com.api.franquicias.franquiciasservice.domain.Franchise;
import com.api.franquicias.franquiciasservice.repository.FranchiseRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
public class FranchiseService {

    private final FranchiseRepository franchiseRepository;

    public FranchiseService(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<Franchise> create(String name) {
        return Mono.defer(() -> franchiseRepository.save(Franchise.builder()
                .id(UUID.randomUUID().toString())
                .name(name)
                .build()));
    }

    public Mono<Franchise> findById(String franchiseId) {
        return franchiseRepository.findById(franchiseId);
    }

    public Mono<Franchise> updateName(String franchiseId, String name) {
        return franchiseRepository.updateName(franchiseId, name);
    }
}
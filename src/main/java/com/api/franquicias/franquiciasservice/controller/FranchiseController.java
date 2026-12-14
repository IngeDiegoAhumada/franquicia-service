package com.api.franquicias.franquiciasservice.controller;

import com.api.franquicias.franquiciasservice.api.dto.CreateFranchiseRequest;
import com.api.franquicias.franquiciasservice.api.dto.UpdateFranchiseNameRequest;
import com.api.franquicias.franquiciasservice.domain.Franchise;
import com.api.franquicias.franquiciasservice.service.FranchiseService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/franchises")
public class FranchiseController {

    private final FranchiseService franchiseService;

    public FranchiseController(FranchiseService franchiseService) {
        this.franchiseService = franchiseService;
    }

    @PostMapping
    public Mono<ResponseEntity<Franchise>> create(
            @Valid @RequestBody CreateFranchiseRequest request) {
        return franchiseService.create(request.name())
                .map(franchise -> ResponseEntity.status(201).body(franchise));
    }

    @GetMapping("/{franchiseId}")
    public Mono<ResponseEntity<Franchise>> findById(
            @PathVariable String franchiseId) {
        return franchiseService.findById(franchiseId)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{franchiseId}")
    public Mono<ResponseEntity<Franchise>> updateName(
            @PathVariable String franchiseId,
            @Valid @RequestBody UpdateFranchiseNameRequest request) {
        return franchiseService.updateName(franchiseId, request.name())
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
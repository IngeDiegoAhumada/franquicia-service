package com.api.franquicias.franquiciasservice.controller;

import com.api.franquicias.franquiciasservice.api.dto.CreateBranchRequest;
import com.api.franquicias.franquiciasservice.api.dto.UpdateBranchNameRequest;
import com.api.franquicias.franquiciasservice.domain.Branch;
import com.api.franquicias.franquiciasservice.service.BranchService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/franchises/{franchiseId}/branches")
public class BranchController {

    private final BranchService branchService;

    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    @PostMapping
    public Mono<ResponseEntity<Branch>> create(
            @PathVariable String franchiseId,
            @Valid @RequestBody CreateBranchRequest request) {
        return branchService.create(franchiseId, request.name())
                .map(branch -> ResponseEntity.status(201).body(branch))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping
    public Flux<Branch> findByFranchiseId(@PathVariable String franchiseId) {
        return branchService.findByFranchiseId(franchiseId);
    }

    @PatchMapping("/{branchId}")
    public Mono<ResponseEntity<Branch>> updateName(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @Valid @RequestBody UpdateBranchNameRequest request) {
        return branchService.updateName(franchiseId, branchId, request.name())
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
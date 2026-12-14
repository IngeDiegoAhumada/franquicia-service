package com.api.franquicias.franquiciasservice.service;

import com.api.franquicias.franquiciasservice.domain.Branch;
import com.api.franquicias.franquiciasservice.domain.Franchise;
import com.api.franquicias.franquiciasservice.repository.BranchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BranchServiceTest {

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private FranchiseService franchiseService;

    @InjectMocks
    private BranchService branchService;

    @Test
    void createSavesBranchWhenFranchiseExists() {
        when(franchiseService.findById("franchise-1"))
                .thenReturn(Mono.just(Franchise.builder()
                        .id("franchise-1")
                        .name("Franquicia")
                        .build()));
        when(branchRepository.save(any(Branch.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(branchService.create("franchise-1", "Sucursal"))
                .assertNext(branch -> {
                    assertNotNull(branch.getId());
                    assertEquals("franchise-1", branch.getFranchiseId());
                    assertEquals("Sucursal", branch.getName());
                })
                .verifyComplete();

        verify(branchRepository).save(any(Branch.class));
    }

    @Test
    void createDoesNotSaveBranchWhenFranchiseDoesNotExist() {
        when(franchiseService.findById("missing-franchise"))
                .thenReturn(Mono.empty());

        StepVerifier.create(branchService.create("missing-franchise", "Sucursal"))
                .verifyComplete();

        verify(branchRepository, never()).save(any(Branch.class));
    }
}
package com.api.franquicias.franquiciasservice.service;

import com.api.franquicias.franquiciasservice.domain.Franchise;
import com.api.franquicias.franquiciasservice.repository.FranchiseRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranchiseServiceTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private FranchiseService franchiseService;

    @Test
    void createGeneratesIdAndSavesFranchise() {
        when(franchiseRepository.save(any(Franchise.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(franchiseService.create("Franquicia"))
                .assertNext(franchise -> {
                    assertNotNull(franchise.getId());
                    assertEquals("Franquicia", franchise.getName());
                })
                .verifyComplete();

        verify(franchiseRepository).save(any(Franchise.class));
    }

    @Test
    void updateNameDelegatesToRepository() {
        Franchise updated = Franchise.builder()
                .id("franchise-1")
                .name("Nombre nuevo")
                .build();

        when(franchiseRepository.updateName("franchise-1", "Nombre nuevo"))
                .thenReturn(Mono.just(updated));

        StepVerifier.create(franchiseService.updateName(
                        "franchise-1", "Nombre nuevo"))
                .expectNext(updated)
                .verifyComplete();

        verify(franchiseRepository).updateName("franchise-1", "Nombre nuevo");
    }
}
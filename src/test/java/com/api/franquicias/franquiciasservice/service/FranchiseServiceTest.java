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

/**
 * FranchiseServiceTest
 *
 * @author Diego Ahumada
 *
 * Prueba la generación de identificadores y delegación del servicio de franquicias.
 */
@ExtendWith(MockitoExtension.class)
class FranchiseServiceTest {

    /** Repositorio simulado que captura las operaciones de persistencia. */
    @Mock
    private FranchiseRepository franchiseRepository;

    /** Servicio bajo prueba con el repositorio simulado. */
    @InjectMocks
    private FranchiseService franchiseService;

    /** Comprueba que la creación genera un identificador y persiste la franquicia. */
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

    /** Comprueba que la actualización delega al repositorio y propaga su resultado. */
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
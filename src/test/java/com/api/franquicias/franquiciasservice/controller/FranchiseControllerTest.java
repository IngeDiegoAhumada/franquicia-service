package com.api.franquicias.franquiciasservice.controller;

import com.api.franquicias.franquiciasservice.domain.Franchise;
import com.api.franquicias.franquiciasservice.service.FranchiseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import static org.mockito.Mockito.when;

/**
 * FranchiseControllerTest
 *
 * @author Diego Ahumada
 *
 * Verifica las respuestas HTTP del controlador de franquicias en un contexto WebFlux.
 */
@WebFluxTest(FranchiseController.class)
class FranchiseControllerTest {

    /** Cliente HTTP de prueba para invocar endpoints sin levantar un servidor externo. */
    @Autowired
    private WebTestClient webTestClient;

    /** Sustituto del servicio que permite controlar los resultados de cada escenario. */
    @MockitoBean
    private FranchiseService franchiseService;

    /** Comprueba que una actualización exitosa devuelve la franquicia modificada. */
    @Test
    void updateNameReturnsUpdatedFranchise() {
        Franchise updated = Franchise.builder()
                .id("franchise-1")
                .name("Nombre nuevo")
                .build();

        when(franchiseService.updateName("franchise-1", "Nombre nuevo"))
                .thenReturn(Mono.just(updated));

        webTestClient.patch()
                .uri("/api/v1/franchises/franchise-1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"name":"Nombre nuevo"}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Nombre nuevo");
    }

    /** Comprueba que el controlador responde 404 cuando el servicio no encuentra la franquicia. */
    @Test
    void updateNameReturnsNotFoundWhenFranchiseDoesNotExist() {
        when(franchiseService.updateName("missing", "Nombre nuevo"))
                .thenReturn(Mono.empty());

        webTestClient.patch()
                .uri("/api/v1/franchises/missing")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"name":"Nombre nuevo"}
                        """)
                .exchange()
                .expectStatus().isNotFound();
    }
}
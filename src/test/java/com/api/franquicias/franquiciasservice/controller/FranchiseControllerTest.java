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

@WebFluxTest(FranchiseController.class)
class FranchiseControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private FranchiseService franchiseService;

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
package com.api.franquicias.franquiciasservice.controller;

import com.api.franquicias.franquiciasservice.domain.Product;
import com.api.franquicias.franquiciasservice.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import static org.mockito.Mockito.when;

/**
 * ProductControllerTest
 *
 * @author Diego Ahumada
 *
 * Verifica las respuestas HTTP del controlador de productos en un contexto WebFlux.
 */
@WebFluxTest(ProductController.class)
class ProductControllerTest {

    /** Cliente HTTP de prueba para invocar endpoints sin levantar un servidor externo. */
    @Autowired
    private WebTestClient webTestClient;

    /** Sustituto del servicio que permite controlar los resultados de cada escenario. */
    @MockitoBean
    private ProductService productService;

    /** Comprueba que una actualización exitosa devuelve el producto con el nuevo nombre. */
    @Test
    void updateNameReturnsUpdatedProduct() {
        Product updated = Product.builder()
                .id("product-1")
                .franchiseId("franchise-1")
                .branchId("branch-1")
                .name("Nombre nuevo")
                .build();

        when(productService.updateName("branch-1", "product-1", "Nombre nuevo"))
                .thenReturn(Mono.just(updated));

        webTestClient.patch()
                .uri("/api/v1/branches/branch-1/products/product-1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"name":"Nombre nuevo"}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Nombre nuevo");
    }

    /** Comprueba que el controlador responde 404 cuando el producto no existe. */
    @Test
    void updateNameReturnsNotFoundWhenProductDoesNotExist() {
        when(productService.updateName("branch-1", "missing", "Nombre nuevo"))
                .thenReturn(Mono.empty());

        webTestClient.patch()
                .uri("/api/v1/branches/branch-1/products/missing")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"name":"Nombre nuevo"}
                        """)
                .exchange()
                .expectStatus().isNotFound();
    }
}
package com.api.franquicias.franquiciasservice.service;

import com.api.franquicias.franquiciasservice.domain.Branch;
import com.api.franquicias.franquiciasservice.domain.Product;
import com.api.franquicias.franquiciasservice.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * ProductServiceTest
 *
 * @author Diego Ahumada
 *
 * Prueba la validación de sucursal y conservación de datos en el servicio de productos.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    /** Repositorio simulado para observar las operaciones de almacenamiento de productos. */
    @Mock
    private ProductRepository productRepository;

    /** Servicio simulado que determina si existe la sucursal del producto. */
    @Mock
    private BranchService branchService;

    /** Servicio bajo prueba con las dependencias simuladas. */
    @InjectMocks
    private ProductService productService;

    /** Verifica que se asigne un identificador y se guarde un producto con sucursal válida. */
    @Test
    void createGeneratesIdAndSavesProductWhenBranchExists() {
        when(branchService.findById("franchise-1", "branch-1"))
                .thenReturn(Mono.just(Branch.builder()
                        .id("branch-1")
                        .franchiseId("franchise-1")
                        .name("Sucursal")
                        .build()));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(productService.create(Product.builder()
                        .franchiseId("franchise-1")
                        .branchId("branch-1")
                        .name("Producto")
                        .stock(5)
                        .price(new BigDecimal("12.50"))
                        .status("ACTIVE")
                        .build()))
                .assertNext(product -> {
                    assertNotNull(product.getId());
                    assertEquals("franchise-1", product.getFranchiseId());
                    assertEquals("branch-1", product.getBranchId());
                })
                .verifyComplete();

        verify(productRepository).save(any(Product.class));
    }

    /** Verifica que no se guarde el producto cuando la sucursal no existe. */
    @Test
    void createDoesNotSaveProductWhenBranchDoesNotExist() {
        when(branchService.findById("franchise-1", "branch-1"))
                .thenReturn(Mono.empty());

        StepVerifier.create(productService.create(Product.builder()
                        .franchiseId("franchise-1")
                        .branchId("branch-1")
                        .name("Producto")
                        .build()))
                .verifyComplete();

        verify(productRepository, never()).save(any(Product.class));
    }

    /** Verifica que renombrar un producto conserva sus demás atributos de dominio. */
    @Test
    void updateNamePreservesOtherProductFields() {
        Product existing = Product.builder()
                .id("product-1")
                .franchiseId("franchise-1")
                .branchId("branch-1")
                .name("Nombre anterior")
                .description("Descripción")
                .stock(5)
                .price(new BigDecimal("12.50"))
                .status("ACTIVE")
                .build();

        when(productRepository.findById("branch-1", "product-1"))
                .thenReturn(Mono.just(existing));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(productService.updateName(
                        "branch-1", "product-1", "Nombre nuevo"))
                .assertNext(updated -> {
                    assertEquals("Nombre nuevo", updated.getName());
                    assertEquals(existing.getId(), updated.getId());
                    assertEquals(existing.getFranchiseId(), updated.getFranchiseId());
                    assertEquals(existing.getBranchId(), updated.getBranchId());
                    assertEquals(existing.getStock(), updated.getStock());
                    assertEquals(existing.getPrice(), updated.getPrice());
                    assertEquals(existing.getStatus(), updated.getStatus());
                })
                .verifyComplete();
    }
}
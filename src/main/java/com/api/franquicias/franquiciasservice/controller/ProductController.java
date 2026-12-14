package com.api.franquicias.franquiciasservice.controller;

import com.api.franquicias.franquiciasservice.api.dto.CreateProductRequest;
import com.api.franquicias.franquiciasservice.api.dto.UpdateProductNameRequest;
import com.api.franquicias.franquiciasservice.domain.Product;
import com.api.franquicias.franquiciasservice.service.ProductService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;

/**
 * ProductController
 *
 * @author Diego Ahumada
 *
 * Expone las operaciones HTTP de consulta y administración de productos.
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Productos", description = "Operaciones de consulta y administración de productos.")
public class ProductController {

    /** Servicio de aplicación que ejecuta la lógica de productos. */
    private final ProductService productService;

    /**
     * Crea el controlador con el servicio de productos.
     *
     * @param productService lógica de negocio de productos
     */
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Registra un producto y devuelve su URI de consulta en la cabecera Location.
     *
     * @param request datos validados del producto
     * @return un {@link Mono} con la respuesta HTTP 201 y el producto creado
     */
    @PostMapping("/products")
    @Operation(summary = "Crear producto",
            description = "Registra un producto en una sucursal existente.")
    public Mono<ResponseEntity<Product>> create(
            @Valid @RequestBody CreateProductRequest request) {
        Product product = Product.builder()
                .franchiseId(request.franchiseId())
                .branchId(request.branchId())
                .name(request.name())
                .description(request.description())
                .stock(request.stock())
                .price(request.price())
                .status("ACTIVE")
                .build();

        return productService.create(product)
                .map(created -> {
                    URI location = UriComponentsBuilder
                            .fromPath("/api/v1/branches/{branchId}/products/{productId}")
                            .buildAndExpand(created.getBranchId(), created.getId())
                            .toUri();

                    return ResponseEntity.created(location).body(created);
                });
    }

    /**
     * Lista los productos de una sucursal.
     *
     * @param branchId identificador de la sucursal
     * @return un {@link Flux} que emite los productos encontrados
     */
    @GetMapping("/branches/{branchId}/products")
    @Operation(summary = "Listar productos de una sucursal",
            description = "Devuelve todos los productos asociados a la sucursal indicada.")
    public Flux<Product> findByBranchId(@PathVariable String branchId) {
        return productService.findByBranchId(branchId);
    }

    /**
     * Lista los productos de todas las sucursales de una franquicia.
     *
     * @param franchiseId identificador de la franquicia
     * @return un {@link Flux} que emite los productos encontrados
     */
    @GetMapping("/franchises/{franchiseId}/products")
    @Operation(summary = "Listar productos de una franquicia",
            description = "Devuelve todos los productos pertenecientes a las sucursales de la franquicia.")
    public Flux<Product> findByFranchiseId(@PathVariable String franchiseId) {
        return productService.findByFranchiseId(franchiseId);
    }

    /**
     * Busca un producto dentro de una sucursal.
     *
     * @param branchId identificador de la sucursal
     * @param productId identificador del producto
     * @return un {@link Mono} con la respuesta HTTP 200 o 404 si no existe
     */
    @GetMapping("/branches/{branchId}/products/{productId}")
    @Operation(summary = "Consultar producto",
            description = "Obtiene un producto por sucursal e identificador de producto.")
    public Mono<ResponseEntity<Product>> findById(
            @PathVariable String branchId,
            @PathVariable String productId) {
        return productService.findById(branchId, productId)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    /**
     * Elimina un producto de una sucursal.
     *
     * @param branchId identificador de la sucursal
     * @param productId identificador del producto
     * @return un {@link Mono} que completa con la respuesta HTTP 204
     */
    @DeleteMapping("/branches/{branchId}/products/{productId}")
    @Operation(summary = "Eliminar producto",
            description = "Elimina el producto indicado de la sucursal.")
    public Mono<ResponseEntity<Void>> delete(
            @PathVariable String branchId,
            @PathVariable String productId) {
        return productService.deleteById(branchId, productId)
                .thenReturn(ResponseEntity.noContent().build());
    }

    /**
     * Actualiza el nombre de un producto sin modificar sus demás datos.
     *
     * @param branchId identificador de la sucursal
     * @param productId identificador del producto
     * @param request datos validados con el nuevo nombre
     * @return un {@link Mono} con la respuesta HTTP 200 o 404 si no existe
     */
    @PatchMapping("/branches/{branchId}/products/{productId}")
    @Operation(summary = "Actualizar nombre de producto",
            description = "Modifica únicamente el nombre del producto indicado.")
    public Mono<ResponseEntity<Product>> updateName(
            @PathVariable String branchId,
            @PathVariable String productId,
            @Valid @RequestBody UpdateProductNameRequest request) {
        return productService.updateName(branchId, productId, request.name())
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
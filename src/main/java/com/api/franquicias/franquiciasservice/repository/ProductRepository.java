package com.api.franquicias.franquiciasservice.repository;

import com.api.franquicias.franquiciasservice.domain.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * ProductRepository
 *
 * @author Diego Ahumada
 *
 * Contrato de persistencia reactiva para productos.
 */
public interface ProductRepository {

    /**
     * Guarda un producto nuevo o reemplaza el registrado con la misma clave.
     *
     * @param product producto por guardar
     * @return un {@link Mono} con el producto persistido
     */
    Mono<Product> save(Product product);

    /**
     * Busca un producto dentro de una sucursal.
     *
     * @param branchId identificador de la sucursal
     * @param productId identificador del producto
     * @return un {@link Mono} con el producto, o vacío si no existe
     */
    Mono<Product> findById(String branchId, String productId);

    /**
     * Consulta todos los productos de una sucursal.
     *
     * @param branchId identificador de la sucursal
     * @return un {@link Flux} que emite los productos encontrados
     */
    Flux<Product> findByBranchId(String branchId);

    /**
     * Consulta todos los productos de las sucursales de una franquicia.
     *
     * @param franchiseId identificador de la franquicia
     * @return un {@link Flux} que emite los productos encontrados
     */
    Flux<Product> findByFranchiseId(String franchiseId);

    /**
     * Elimina el producto identificado.
     *
     * @param branchId identificador de la sucursal
     * @param productId identificador del producto
     * @return un {@link Mono} que completa cuando termina la eliminación
     */
    Mono<Void> deleteById(String branchId, String productId);
}
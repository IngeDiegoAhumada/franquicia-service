package com.api.franquicias.franquiciasservice.repository;

import com.api.franquicias.franquiciasservice.domain.Branch;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * BranchRepository
 *
 * @author Diego Ahumada
 *
 * Contrato de persistencia reactiva para las sucursales.
 */
public interface BranchRepository {

    /**
     * Guarda una sucursal nueva o reemplaza la existente.
     *
     * @param branch sucursal por guardar
     * @return un {@link Mono} con la sucursal persistida
     */
    Mono<Branch> save(Branch branch);

    /**
     * Busca una sucursal dentro de una franquicia.
     *
     * @param franchiseId identificador de la franquicia
     * @param branchId identificador de la sucursal
     * @return un {@link Mono} con la sucursal, o vacío si no existe
     */
    Mono<Branch> findById(String franchiseId, String branchId);

    /**
     * Consulta las sucursales de una franquicia.
     *
     * @param franchiseId identificador de la franquicia
     * @return un {@link Flux} que emite las sucursales encontradas
     */
    Flux<Branch> findByFranchiseId(String franchiseId);

    /**
     * Cambia el nombre de la sucursal si está registrada.
     *
     * @param franchiseId identificador de la franquicia
     * @param branchId identificador de la sucursal
     * @param name nuevo nombre
     * @return un {@link Mono} con la sucursal actualizada, o vacío si no existe
     */
    Mono<Branch> updateName(String franchiseId, String branchId, String name);
}
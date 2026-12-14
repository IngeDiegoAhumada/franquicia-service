package com.api.franquicias.franquiciasservice.repository;

import com.api.franquicias.franquiciasservice.domain.Franchise;
import reactor.core.publisher.Mono;

/**
 * FranchiseRepository
 *
 * @author Diego Ahumada
 *
 * Contrato de persistencia reactiva para las franquicias.
 */
public interface FranchiseRepository {

    /**
     * Guarda una franquicia nueva o reemplaza la existente.
     *
     * @param franchise franquicia por guardar
     * @return un {@link Mono} con la franquicia persistida
     */
    Mono<Franchise> save(Franchise franchise);

    /**
     * Busca una franquicia por su identificador.
     *
     * @param franchiseId identificador de la franquicia
     * @return un {@link Mono} con la franquicia, o vacío si no existe
     */
    Mono<Franchise> findById(String franchiseId);

    /**
     * Cambia el nombre de una franquicia registrada.
     *
     * @param franchiseId identificador de la franquicia
     * @param name nuevo nombre
     * @return un {@link Mono} con la franquicia actualizada, o vacío si no existe
     */
    Mono<Franchise> updateName(String franchiseId, String name);
}
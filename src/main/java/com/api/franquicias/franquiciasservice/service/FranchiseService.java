package com.api.franquicias.franquiciasservice.service;

import com.api.franquicias.franquiciasservice.domain.Franchise;
import com.api.franquicias.franquiciasservice.repository.FranchiseRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * FranchiseService
 *
 * @author Diego Ahumada
 *
 * Coordina la creación, consulta y modificación de franquicias.
 */
@Service
public class FranchiseService {

    /** Repositorio que persiste y consulta las franquicias. */
    private final FranchiseRepository franchiseRepository;

    /**
     * Crea el servicio con el repositorio de franquicias.
     *
     * @param franchiseRepository acceso a los datos de franquicia
     */
    public FranchiseService(FranchiseRepository franchiseRepository) {
        this.franchiseRepository = franchiseRepository;
    }

    /**
     * Genera un identificador y persiste una franquicia nueva.
     *
     * @param name nombre de la franquicia
     * @return un {@link Mono} con la franquicia guardada
     */
    public Mono<Franchise> create(String name) {
        return Mono.defer(() -> franchiseRepository.save(Franchise.builder()
                .id(UUID.randomUUID().toString())
                .name(name)
                .build()));
    }

    /**
     * Busca una franquicia por su identificador.
     *
     * @param franchiseId identificador de la franquicia
     * @return un {@link Mono} con la franquicia, o vacío si no existe
     */
    public Mono<Franchise> findById(String franchiseId) {
        return franchiseRepository.findById(franchiseId);
    }

    /**
     * Actualiza el nombre de una franquicia.
     *
     * @param franchiseId identificador de la franquicia
     * @param name nuevo nombre
     * @return un {@link Mono} con la franquicia actualizada, o vacío si no existe
     */
    public Mono<Franchise> updateName(String franchiseId, String name) {
        return franchiseRepository.updateName(franchiseId, name);
    }
}
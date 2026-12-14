package com.api.franquicias.franquiciasservice.service;

import com.api.franquicias.franquiciasservice.domain.Branch;
import com.api.franquicias.franquiciasservice.repository.BranchRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * BranchService
 *
 * @author Diego Ahumada
 *
 * Coordina las operaciones de negocio relacionadas con sucursales.
 */
@Service
public class BranchService {

    /** Persistencia de sucursales, usada para crear y consultar sus datos. */
    private final BranchRepository branchRepository;
    /** Servicio que valida la existencia de la franquicia antes de crear sucursales. */
    private final FranchiseService franchiseService;

    /**
     * Crea el servicio con sus dependencias de sucursales y franquicias.
     *
     * @param branchRepository acceso a los datos de sucursal
     * @param franchiseService servicio para comprobar franquicias existentes
     */
    public BranchService(
            BranchRepository branchRepository,
            FranchiseService franchiseService) {
        this.branchRepository = branchRepository;
        this.franchiseService = franchiseService;
    }

    /**
     * Crea una sucursal solo cuando existe su franquicia propietaria.
     *
     * @param franchiseId identificador de la franquicia
     * @param name nombre de la sucursal
     * @return un {@link Mono} con la sucursal guardada, vacío si no existe la franquicia
     */
    public Mono<Branch> create(String franchiseId, String name) {
        return franchiseService.findById(franchiseId)
                .flatMap(franchise -> branchRepository.save(Branch.builder()
                        .id(UUID.randomUUID().toString())
                        .franchiseId(franchise.getId())
                        .name(name)
                        .build()));
    }

    /**
     * Busca una sucursal dentro de la franquicia indicada.
     *
     * @param franchiseId identificador de la franquicia
     * @param branchId identificador de la sucursal
     * @return un {@link Mono} con la sucursal, o vacío si no se encuentra
     */
    public Mono<Branch> findById(String franchiseId, String branchId) {
        return branchRepository.findById(franchiseId, branchId);
    }

    /**
     * Obtiene todas las sucursales de una franquicia.
     *
     * @param franchiseId identificador de la franquicia
     * @return un {@link Flux} que emite las sucursales encontradas
     */
    public Flux<Branch> findByFranchiseId(String franchiseId) {
        return branchRepository.findByFranchiseId(franchiseId);
    }

    /**
     * Cambia el nombre de una sucursal existente.
     *
     * @param franchiseId identificador de la franquicia
     * @param branchId identificador de la sucursal
     * @param name nuevo nombre
     * @return un {@link Mono} con la sucursal modificada, o vacío si no existe
     */
    public Mono<Branch> updateName(String franchiseId, String branchId, String name) {
        return branchRepository.updateName(franchiseId, branchId, name);
    }
}
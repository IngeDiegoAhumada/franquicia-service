package com.api.franquicias.franquiciasservice.controller;

import com.api.franquicias.franquiciasservice.api.dto.CreateFranchiseRequest;
import com.api.franquicias.franquiciasservice.api.dto.UpdateFranchiseNameRequest;
import com.api.franquicias.franquiciasservice.domain.Franchise;
import com.api.franquicias.franquiciasservice.service.FranchiseService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * FranchiseController
 *
 * @author Diego Ahumada
 *
 * Expone los endpoints HTTP de administración de franquicias.
 */
@RestController
@RequestMapping("/api/v1/franchises")
@Tag(name = "Franquicias", description = "Operaciones de administración de franquicias.")
public class FranchiseController {

    /** Servicio de aplicación que resuelve las operaciones sobre franquicias. */
    private final FranchiseService franchiseService;

    /**
     * Crea el controlador con su servicio de franquicias.
     *
     * @param franchiseService lógica de negocio de franquicias
     */
    public FranchiseController(FranchiseService franchiseService) {
        this.franchiseService = franchiseService;
    }

    /**
     * Registra una franquicia nueva.
     *
     * @param request datos validados para crearla
     * @return un {@link Mono} con la respuesta HTTP 201 y la franquicia creada
     */
    @PostMapping
    @Operation(summary = "Crear franquicia",
            description = "Registra una franquicia con el nombre indicado.")
    public Mono<ResponseEntity<Franchise>> create(
            @Valid @RequestBody CreateFranchiseRequest request) {
        return franchiseService.create(request.name())
                .map(franchise -> ResponseEntity.status(201).body(franchise));
    }

    /**
     * Busca una franquicia por su identificador.
     *
     * @param franchiseId identificador de la franquicia
     * @return un {@link Mono} con la respuesta HTTP 200 o 404 si no existe
     */
    @GetMapping("/{franchiseId}")
    @Operation(summary = "Consultar franquicia",
            description = "Obtiene una franquicia por su identificador.")
    public Mono<ResponseEntity<Franchise>> findById(
            @PathVariable String franchiseId) {
        return franchiseService.findById(franchiseId)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    /**
     * Actualiza el nombre de una franquicia.
     *
     * @param franchiseId identificador de la franquicia
     * @param request datos validados con el nuevo nombre
     * @return un {@link Mono} con la respuesta HTTP 200 o 404 si no existe
     */
    @PatchMapping("/{franchiseId}")
    @Operation(summary = "Actualizar nombre de franquicia",
            description = "Modifica únicamente el nombre de la franquicia indicada.")
    public Mono<ResponseEntity<Franchise>> updateName(
            @PathVariable String franchiseId,
            @Valid @RequestBody UpdateFranchiseNameRequest request) {
        return franchiseService.updateName(franchiseId, request.name())
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
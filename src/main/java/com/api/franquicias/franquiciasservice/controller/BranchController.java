package com.api.franquicias.franquiciasservice.controller;

import com.api.franquicias.franquiciasservice.api.dto.CreateBranchRequest;
import com.api.franquicias.franquiciasservice.api.dto.UpdateBranchNameRequest;
import com.api.franquicias.franquiciasservice.domain.Branch;
import com.api.franquicias.franquiciasservice.service.BranchService;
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
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * BranchController
 *
 * @author Diego Ahumada
 *
 * Expone las operaciones HTTP para administrar sucursales de una franquicia.
 */
@RestController
@RequestMapping("/api/v1/franchises/{franchiseId}/branches")
@Tag(name = "Sucursales", description = "Operaciones de sucursales asociadas a una franquicia.")
public class BranchController {

    /** Servicio de aplicación que ejecuta las operaciones sobre sucursales. */
    private final BranchService branchService;

    /**
     * Crea el controlador con el servicio que atiende sus solicitudes.
     *
     * @param branchService lógica de negocio de sucursales
     */
    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    /**
     * Registra una sucursal dentro de la franquicia indicada.
     *
     * @param franchiseId identificador de la franquicia propietaria
     * @param request datos validados para crear la sucursal
     * @return un {@link Mono} con la respuesta HTTP 201 o 404 si no existe la franquicia
     */
    @PostMapping
    @Operation(summary = "Crear sucursal",
            description = "Crea una sucursal dentro de la franquicia indicada.")
    public Mono<ResponseEntity<Branch>> create(
            @PathVariable String franchiseId,
            @Valid @RequestBody CreateBranchRequest request) {
        return branchService.create(franchiseId, request.name())
                .map(branch -> ResponseEntity.status(201).body(branch))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    /**
     * Recupera las sucursales asociadas a una franquicia.
     *
     * @param franchiseId identificador de la franquicia
     * @return un {@link Flux} que emite las sucursales encontradas
     */
    @GetMapping
    @Operation(summary = "Listar sucursales de una franquicia",
            description = "Devuelve las sucursales asociadas al identificador de franquicia.")
    public Flux<Branch> findByFranchiseId(@PathVariable String franchiseId) {
        return branchService.findByFranchiseId(franchiseId);
    }

    /**
     * Cambia el nombre de una sucursal existente.
     *
     * @param franchiseId identificador de la franquicia propietaria
     * @param branchId identificador de la sucursal
     * @param request datos validados con el nuevo nombre
     * @return un {@link Mono} con la respuesta HTTP 200 o 404 si no existe la sucursal
     */
    @PatchMapping("/{branchId}")
    @Operation(summary = "Actualizar nombre de sucursal",
            description = "Modifica únicamente el nombre de una sucursal de la franquicia indicada.")
    public Mono<ResponseEntity<Branch>> updateName(
            @PathVariable String franchiseId,
            @PathVariable String branchId,
            @Valid @RequestBody UpdateBranchNameRequest request) {
        return branchService.updateName(franchiseId, branchId, request.name())
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
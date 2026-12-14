package com.api.franquicias.franquiciasservice.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * CreateFranchiseRequest
 *
 * @author Diego Ahumada
 *
 * Datos validados para crear una franquicia.
 * @param name nombre de la franquicia; no puede estar vacío ni superar 120 caracteres
 */
public record CreateFranchiseRequest(
        @NotBlank @Size(max = 120) String name
) {
}
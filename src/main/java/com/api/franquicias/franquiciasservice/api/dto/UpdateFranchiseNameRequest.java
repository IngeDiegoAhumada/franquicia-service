package com.api.franquicias.franquiciasservice.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * UpdateFranchiseNameRequest
 *
 * @author Diego Ahumada
 *
 * Datos validados para cambiar el nombre de una franquicia.
 * @param name nuevo nombre, obligatorio y de hasta 120 caracteres
 */
public record UpdateFranchiseNameRequest(
        @NotBlank @Size(max = 120) String name
) {
}
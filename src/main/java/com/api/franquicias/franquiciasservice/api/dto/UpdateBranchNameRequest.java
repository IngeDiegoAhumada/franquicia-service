package com.api.franquicias.franquiciasservice.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * UpdateBranchNameRequest
 *
 * @author Diego Ahumada
 *
 * Datos validados para cambiar el nombre de una sucursal.
 * @param name nuevo nombre, obligatorio y de hasta 120 caracteres
 */
public record UpdateBranchNameRequest(
        @NotBlank @Size(max = 120) String name
) {
}
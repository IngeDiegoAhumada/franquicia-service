package com.api.franquicias.franquiciasservice.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * CreateBranchRequest
 *
 * @author Diego Ahumada
 *
 * Datos validados para crear una sucursal.
 * @param name nombre de la sucursal; no puede estar vacío ni superar 120 caracteres
 */
public record CreateBranchRequest(
        @NotBlank @Size(max = 120) String name
) {
}
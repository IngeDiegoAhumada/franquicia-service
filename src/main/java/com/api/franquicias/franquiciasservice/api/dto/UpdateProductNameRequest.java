package com.api.franquicias.franquiciasservice.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * UpdateProductNameRequest
 *
 * @author Diego Ahumada
 *
 * Datos validados para cambiar el nombre de un producto.
 * @param name nuevo nombre, obligatorio y de hasta 120 caracteres
 */
public record UpdateProductNameRequest(
        @NotBlank @Size(max = 120) String name
) {
}
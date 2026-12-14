package com.api.franquicias.franquiciasservice.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * CreateProductRequest
 *
 * @author Diego Ahumada
 *
 * Datos validados para registrar un producto en una sucursal.
 * @param franchiseId identificador de la franquicia propietaria
 * @param branchId identificador de la sucursal a la que pertenece el producto
 * @param name nombre del producto, obligatorio y de hasta 120 caracteres
 * @param description descripción opcional de hasta 500 caracteres
 * @param stock existencias iniciales, valor obligatorio igual o mayor que cero
 * @param price precio obligatorio, estrictamente positivo
 */
public record CreateProductRequest(
        @NotBlank String franchiseId,
        @NotBlank String branchId,
        @NotBlank @Size(max = 120) String name,
        @Size(max = 500) String description,
        @NotNull @PositiveOrZero Integer stock,
        @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal price
) {
}
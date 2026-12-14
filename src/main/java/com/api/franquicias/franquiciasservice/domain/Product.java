package com.api.franquicias.franquiciasservice.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Product
 *
 * @author Diego Ahumada
 *
 * Representa un producto y sus datos de inventario y precio.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    /** Identificador único del producto. */
    private String id;
    /** Identificador de la franquicia a la que pertenece el producto. */
    private String franchiseId;
    /** Identificador de la sucursal que mantiene este producto. */
    private String branchId;
    /** Nombre visible del producto. */
    private String name;
    /** Descripción opcional del producto. */
    private String description;
    /** Unidades disponibles en inventario. */
    private Integer stock;
    /** Precio unitario del producto. */
    private BigDecimal price;
    /** Estado operativo del producto, por ejemplo, activo. */
    private String status;
}
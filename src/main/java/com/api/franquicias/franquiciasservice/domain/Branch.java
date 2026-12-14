package com.api.franquicias.franquiciasservice.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Branch
 *
 * @author Diego Ahumada
 *
 * Representa una sucursal perteneciente a una franquicia.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Branch {
    /** Identificador único de la sucursal. */
    private String id;
    /** Identificador de la franquicia propietaria. */
    private String franchiseId;
    /** Nombre visible de la sucursal. */
    private String name;
}
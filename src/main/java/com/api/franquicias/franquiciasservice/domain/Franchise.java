package com.api.franquicias.franquiciasservice.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Representa una franquicia administrada por el servicio. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Franchise {
    /** Identificador único de la franquicia. */
    private String id;
    /** Nombre visible de la franquicia. */
    private String name;
}
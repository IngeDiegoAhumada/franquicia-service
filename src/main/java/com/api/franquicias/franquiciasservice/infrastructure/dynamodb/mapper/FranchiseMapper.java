package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.mapper;

import com.api.franquicias.franquiciasservice.domain.Franchise;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model.FranchiseItem;
import org.springframework.stereotype.Component;

/**
 * FranchiseMapper
 *
 * @author Diego Ahumada
 *
 * Convierte franquicias entre el modelo de dominio y el esquema DynamoDB.
 */
@Component
public class FranchiseMapper {

    /**
     * Convierte una franquicia a su representación persistible y compone sus claves.
     *
     * @param franchise franquicia del dominio
     * @return elemento con claves y atributos listos para DynamoDB
     */
    public FranchiseItem toItem(Franchise franchise) {
        FranchiseItem item = new FranchiseItem();
        item.setPk("FRANCHISE#" + franchise.getId());
        item.setSk("METADATA");
        item.setId(franchise.getId());
        item.setName(franchise.getName());
        return item;
    }

    /**
     * Reconstruye una franquicia del dominio a partir de un elemento almacenado.
     *
     * @param item elemento leído de DynamoDB
     * @return franquicia del dominio
     */
    public Franchise toDomain(FranchiseItem item) {
        return Franchise.builder()
                .id(item.getId())
                .name(item.getName())
                .build();
    }
}
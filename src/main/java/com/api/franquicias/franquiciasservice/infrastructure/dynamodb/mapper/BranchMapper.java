package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.mapper;

import com.api.franquicias.franquiciasservice.domain.Branch;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model.BranchItem;
import org.springframework.stereotype.Component;

/**
 * BranchMapper
 *
 * @author Diego Ahumada
 *
 * Convierte sucursales entre el modelo de dominio y el esquema DynamoDB.
 */
@Component
public class BranchMapper {

    /**
     * Convierte una sucursal a su representación persistible y compone sus claves.
     *
     * @param branch sucursal del dominio
     * @return elemento con claves y atributos listos para DynamoDB
     */
    public BranchItem toItem(Branch branch) {
        BranchItem item = new BranchItem();
        item.setPk("FRANCHISE#" + branch.getFranchiseId());
        item.setSk("BRANCH#" + branch.getId());
        item.setId(branch.getId());
        item.setFranchiseId(branch.getFranchiseId());
        item.setName(branch.getName());
        return item;
    }

    /**
     * Reconstruye una sucursal del dominio a partir de un elemento almacenado.
     *
     * @param item elemento leído de DynamoDB
     * @return sucursal del dominio
     */
    public Branch toDomain(BranchItem item) {
        return Branch.builder()
                .id(item.getId())
                .franchiseId(item.getFranchiseId())
                .name(item.getName())
                .build();
    }
}
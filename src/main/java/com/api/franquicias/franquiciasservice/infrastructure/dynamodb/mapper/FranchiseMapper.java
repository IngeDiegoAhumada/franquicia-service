package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.mapper;

import com.api.franquicias.franquiciasservice.domain.Franchise;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model.FranchiseItem;
import org.springframework.stereotype.Component;

@Component
public class FranchiseMapper {

    public FranchiseItem toItem(Franchise franchise) {
        FranchiseItem item = new FranchiseItem();
        item.setPk("FRANCHISE#" + franchise.getId());
        item.setSk("METADATA");
        item.setId(franchise.getId());
        item.setName(franchise.getName());
        return item;
    }

    public Franchise toDomain(FranchiseItem item) {
        return Franchise.builder()
                .id(item.getId())
                .name(item.getName())
                .build();
    }
}
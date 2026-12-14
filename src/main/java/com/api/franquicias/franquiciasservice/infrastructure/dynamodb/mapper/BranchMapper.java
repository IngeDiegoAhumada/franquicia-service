package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.mapper;

import com.api.franquicias.franquiciasservice.domain.Branch;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model.BranchItem;
import org.springframework.stereotype.Component;

@Component
public class BranchMapper {

    public BranchItem toItem(Branch branch) {
        BranchItem item = new BranchItem();
        item.setPk("FRANCHISE#" + branch.getFranchiseId());
        item.setSk("BRANCH#" + branch.getId());
        item.setId(branch.getId());
        item.setFranchiseId(branch.getFranchiseId());
        item.setName(branch.getName());
        return item;
    }

    public Branch toDomain(BranchItem item) {
        return Branch.builder()
                .id(item.getId())
                .franchiseId(item.getFranchiseId())
                .name(item.getName())
                .build();
    }
}
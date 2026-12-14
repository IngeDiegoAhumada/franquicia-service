package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.mapper;

import com.api.franquicias.franquiciasservice.domain.Product;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model.ProductItem;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductItem toItem(Product product) {
        ProductItem item = new ProductItem();
        item.setPk("BRANCH#" + product.getBranchId());
        item.setSk("PRODUCT#" + product.getId());
        item.setGsi1pk("FRANCHISE#" + product.getFranchiseId());
        item.setGsi1sk("BRANCH#" + product.getBranchId() + "#PRODUCT#" + product.getId());
        item.setId(product.getId());
        item.setFranchiseId(product.getFranchiseId());
        item.setBranchId(product.getBranchId());
        item.setName(product.getName());
        item.setDescription(product.getDescription());
        item.setStock(product.getStock());
        item.setPrice(product.getPrice());
        item.setStatus(product.getStatus());
        return item;
    }

    public Product toDomain(ProductItem item) {
        return Product.builder()
                .id(item.getId())
                .franchiseId(item.getFranchiseId())
                .branchId(item.getBranchId())
                .name(item.getName())
                .description(item.getDescription())
                .stock(item.getStock())
                .price(item.getPrice())
                .status(item.getStatus())
                .build();
    }
}
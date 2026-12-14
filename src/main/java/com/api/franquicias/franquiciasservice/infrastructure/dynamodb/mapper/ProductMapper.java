package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.mapper;

import com.api.franquicias.franquiciasservice.domain.Product;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model.ProductItem;
import org.springframework.stereotype.Component;

/**
 * ProductMapper
 *
 * @author Diego Ahumada
 *
 * Convierte productos entre el modelo de dominio y el esquema DynamoDB.
 */
@Component
public class ProductMapper {

    /**
     * Convierte un producto a su representación persistible y genera sus claves
     * para la consulta por sucursal y por franquicia.
     *
     * @param product producto del dominio
     * @return elemento con claves e información listos para DynamoDB
     */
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

    /**
     * Reconstruye un producto del dominio a partir de un elemento almacenado.
     *
     * @param item elemento leído de DynamoDB
     * @return producto del dominio
     */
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
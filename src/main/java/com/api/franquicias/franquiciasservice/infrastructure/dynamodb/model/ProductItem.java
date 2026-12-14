package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.math.BigDecimal;

/**
 * ProductItem
 *
 * @author Diego Ahumada
 *
 * Bean que representa un producto y sus claves de acceso en DynamoDB.
 */
@Data
@NoArgsConstructor
@DynamoDbBean
public class ProductItem {

    /** Clave de partición de la sucursal que contiene el producto. */
    private String pk;
    /** Clave de ordenamiento que identifica el producto dentro de la sucursal. */
    private String sk;
    /** Clave de partición del índice secundario para buscar por franquicia. */
    private String gsi1pk;
    /** Clave de ordenamiento del índice secundario para ordenar productos de la franquicia. */
    private String gsi1sk;
    /** Identificador de dominio del producto. */
    private String id;
    /** Identificador de la franquicia propietaria. */
    private String franchiseId;
    /** Identificador de la sucursal que mantiene el producto. */
    private String branchId;
    /** Nombre visible del producto. */
    private String name;
    /** Descripción opcional del producto. */
    private String description;
    /** Cantidad disponible en inventario. */
    private Integer stock;
    /** Precio unitario del producto. */
    private BigDecimal price;
    /** Estado operativo del producto. */
    private String status;

    /** Devuelve la clave de partición principal del elemento. */
    @DynamoDbPartitionKey
    @DynamoDbAttribute("PK")
    public String getPk() {
        return pk;
    }

    /** Devuelve la clave de ordenamiento principal del elemento. */
    @DynamoDbSortKey
    @DynamoDbAttribute("SK")
    public String getSk() {
        return sk;
    }

    /** Devuelve la partición del índice {@code GSI1}, usada para consultas por franquicia. */
    @DynamoDbSecondaryPartitionKey(indexNames = "GSI1")
    @DynamoDbAttribute("GSI1PK")
    public String getGsi1pk() {
        return gsi1pk;
    }

    /** Devuelve el orden del índice {@code GSI1}, que identifica la sucursal y el producto. */
    @DynamoDbSecondarySortKey(indexNames = "GSI1")
    @DynamoDbAttribute("GSI1SK")
    public String getGsi1sk() {
        return gsi1sk;
    }

    /** Devuelve el identificador de dominio mapeado al atributo {@code id}. */
    @DynamoDbAttribute("id")
    public String getId() {
        return id;
    }

    /** Devuelve el identificador de franquicia mapeado al atributo {@code franchiseId}. */
    @DynamoDbAttribute("franchiseId")
    public String getFranchiseId() {
        return franchiseId;
    }

    /** Devuelve el identificador de sucursal mapeado al atributo {@code branchId}. */
    @DynamoDbAttribute("branchId")
    public String getBranchId() {
        return branchId;
    }

    /** Devuelve el nombre mapeado al atributo {@code name}. */
    @DynamoDbAttribute("name")
    public String getName() {
        return name;
    }

    /** Devuelve la descripción mapeada al atributo {@code description}. */
    @DynamoDbAttribute("description")
    public String getDescription() {
        return description;
    }

    /** Devuelve las existencias mapeadas al atributo {@code stock}. */
    @DynamoDbAttribute("stock")
    public Integer getStock() {
        return stock;
    }

    /** Devuelve el precio mapeado al atributo {@code price}. */
    @DynamoDbAttribute("price")
    public BigDecimal getPrice() {
        return price;
    }

    /** Devuelve el estado mapeado al atributo {@code status}. */
    @DynamoDbAttribute("status")
    public String getStatus() {
        return status;
    }
}
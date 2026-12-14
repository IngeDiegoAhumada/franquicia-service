package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

/**
 * FranchiseItem
 *
 * @author Diego Ahumada
 *
 * Bean que representa una franquicia y sus claves en la tabla de DynamoDB.
 */
@Data
@NoArgsConstructor
@DynamoDbBean
public class FranchiseItem {

    /** Clave de partición compuesta a partir del identificador de la franquicia. */
    private String pk;
    /** Clave de ordenamiento fija que identifica los metadatos de franquicia. */
    private String sk;
    /** Identificador de dominio de la franquicia. */
    private String id;
    /** Nombre visible de la franquicia. */
    private String name;

    /** Devuelve la clave de partición mapeada al atributo {@code PK}. */
    @DynamoDbPartitionKey
    @DynamoDbAttribute("PK")
    public String getPk() {
        return pk;
    }

    /** Devuelve la clave de ordenamiento mapeada al atributo {@code SK}. */
    @DynamoDbSortKey
    @DynamoDbAttribute("SK")
    public String getSk() {
        return sk;
    }

    /** Devuelve el identificador de dominio almacenado como {@code id}. */
    @DynamoDbAttribute("id")
    public String getId() {
        return id;
    }

    /** Devuelve el nombre almacenado como {@code name}. */
    @DynamoDbAttribute("name")
    public String getName() {
        return name;
    }
}
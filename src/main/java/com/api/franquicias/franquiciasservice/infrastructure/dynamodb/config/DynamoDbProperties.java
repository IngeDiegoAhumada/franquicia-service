package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;

/**
 * DynamoDbProperties
 *
 * @author Diego Ahumada
 *
 * Propiedades de conexión y comportamiento de DynamoDB configuradas para la aplicación.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "app.dynamodb")
public class DynamoDbProperties {

    /** Nombre de la tabla usada para las entidades del servicio. */
    private String tableName;
    /** Región AWS que deben usar los clientes de DynamoDB. */
    private String region;
    /** Endpoint opcional empleado para conectarse a una instancia local. */
    private URI endpoint;
    /** Indica si se debe conectar al servidor local en lugar de AWS. */
    private boolean local;
}
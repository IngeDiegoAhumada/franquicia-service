package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.BillingMode;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.Projection;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;

/**
 * DynamoDbTableInitializer
 *
 * @author Diego Ahumada
 *
 * Crea la tabla y el índice secundario requeridos en el perfil local.
 */
@Component
@Profile("local")
@Order(1)
public class DynamoDbTableInitializer implements ApplicationRunner {

    /** Cliente de bajo nivel usado para inspeccionar y crear tablas. */
    private final DynamoDbClient dynamoDbClient;
    /** Configuración que indica el nombre de la tabla por inicializar. */
    private final DynamoDbProperties properties;

    /**
     * Crea el inicializador con el cliente y las propiedades de DynamoDB.
     *
     * @param dynamoDbClient cliente de DynamoDB
     * @param properties configuración de la tabla
     */
    public DynamoDbTableInitializer(
            DynamoDbClient dynamoDbClient,
            DynamoDbProperties properties) {
        this.dynamoDbClient = dynamoDbClient;
        this.properties = properties;
    }

    /**
     * Crea la tabla solo si aún no está registrada en el servidor.
     *
     * @param args argumentos de inicio de la aplicación (no se utilizan)
     */
    @Override
    public void run(ApplicationArguments args) {
        String tableName = properties.getTableName();

        if (dynamoDbClient.listTables().tableNames().contains(tableName)) {
            return;
        }

        dynamoDbClient.createTable(CreateTableRequest.builder()
                .tableName(tableName)
                .billingMode(BillingMode.PAY_PER_REQUEST)
                .attributeDefinitions(
                        attribute("PK"),
                        attribute("SK"),
                        attribute("GSI1PK"),
                        attribute("GSI1SK"))
                .keySchema(
                        key("PK", KeyType.HASH),
                        key("SK", KeyType.RANGE))
                .globalSecondaryIndexes(GlobalSecondaryIndex.builder()
                        .indexName("GSI1")
                        .keySchema(
                                key("GSI1PK", KeyType.HASH),
                                key("GSI1SK", KeyType.RANGE))
                        .projection(Projection.builder()
                                .projectionType(ProjectionType.ALL)
                                .build())
                        .build())
                .build());
    }

    /**
     * Construye la definición de un atributo escalar de tipo cadena.
     *
     * @param name nombre del atributo
     * @return definición de atributo compatible con el esquema de tabla
     */
    private static AttributeDefinition attribute(String name) {
        return AttributeDefinition.builder()
                .attributeName(name)
                .attributeType(ScalarAttributeType.S)
                .build();
    }

    /**
     * Construye una clave de partición o de ordenamiento para el esquema.
     *
     * @param name nombre del atributo que forma la clave
     * @param type tipo de clave, hash o rango
     * @return elemento de esquema de clave
     */
    private static KeySchemaElement key(String name, KeyType type) {
        return KeySchemaElement.builder()
                .attributeName(name)
                .keyType(type)
                .build();
    }
}
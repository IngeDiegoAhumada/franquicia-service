package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbAsyncClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

/**
 * DynamoDbConfig
 *
 * @author Diego Ahumada
 *
 * Configura los clientes de DynamoDB y registra sus versiones mejoradas.
 */
@Configuration
@EnableConfigurationProperties(DynamoDbProperties.class)
public class DynamoDbConfig {

    /**
     * Crea el cliente síncrono y aplica el endpoint y credenciales locales
     * cuando está habilitado el modo local.
     *
     * @param properties configuración regional y de conexión de DynamoDB
     * @return cliente síncrono de bajo nivel
     */
    @Bean
    public DynamoDbClient dynamoDbClient(DynamoDbProperties properties) {
        var builder = DynamoDbClient.builder()
                .region(Region.of(properties.getRegion()));

        if (properties.isLocal()) {
            builder.endpointOverride(properties.getEndpoint())
                    .credentialsProvider(localCredentials());
        }

        return builder.build();
    }

    /**
     * Construye el cliente mejorado síncrono a partir del cliente base.
     *
     * @param dynamoDbClient cliente síncrono de bajo nivel
     * @return cliente mejorado para mapear tablas tipadas
     */
    @Bean
    public DynamoDbEnhancedClient dynamoDbEnhancedClient(DynamoDbClient dynamoDbClient) {
        return DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();
    }

    /**
     * Crea el cliente asíncrono y aplica el endpoint y credenciales locales
     * cuando está habilitado el modo local.
     *
     * @param properties configuración regional y de conexión de DynamoDB
     * @return cliente asíncrono de bajo nivel
     */
    @Bean
    public DynamoDbAsyncClient dynamoDbAsyncClient(DynamoDbProperties properties) {
        var builder = DynamoDbAsyncClient.builder()
                .region(Region.of(properties.getRegion()));

        if (properties.isLocal()) {
            builder.endpointOverride(properties.getEndpoint())
                    .credentialsProvider(localCredentials());
        }

        return builder.build();
    }

    /**
     * Construye el cliente mejorado asíncrono a partir del cliente base.
     *
     * @param dynamoDbAsyncClient cliente asíncrono de bajo nivel
     * @return cliente mejorado para operaciones reactivas con tablas tipadas
     */
    @Bean
    public DynamoDbEnhancedAsyncClient dynamoDbEnhancedAsyncClient(
            DynamoDbAsyncClient dynamoDbAsyncClient) {
        return DynamoDbEnhancedAsyncClient.builder()
                .dynamoDbClient(dynamoDbAsyncClient)
                .build();
    }

    /** Proporciona credenciales ficticias que acepta el servidor local de DynamoDB. */
    private StaticCredentialsProvider localCredentials() {
        return StaticCredentialsProvider.create(
                AwsBasicCredentials.create("local", "local"));
    }
}
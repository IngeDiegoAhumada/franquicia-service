package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.dynamodb.services.local.main.ServerRunner;
import software.amazon.dynamodb.services.local.server.DynamoDBProxyServer;

/**
 * DynamoDbLocalServerConfig
 *
 * @author Diego Ahumada
 *
 * Configura el servidor embebido de DynamoDB cuando se activa el perfil local.
 */
@Configuration
@Profile("local")
public class DynamoDbLocalServerConfig {

    /**
     * Crea el servidor local en el puerto establecido en el endpoint configurado.
     *
     * @param properties propiedades de conexión que definen el puerto
     * @return servidor local, iniciado y detenido por el ciclo de vida de Spring
     * @throws Exception si no se puede crear el servidor
     */
    @Bean(initMethod = "start", destroyMethod = "stop")
    public DynamoDBProxyServer dynamoDbLocalServer(DynamoDbProperties properties)
            throws Exception {
        return ServerRunner.createServerFromCommandLineArgs(new String[]{
                "-inMemory",
                "-port",
                Integer.toString(properties.getEndpoint().getPort())
        });
    }
}
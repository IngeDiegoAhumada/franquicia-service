package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.dynamodb.services.local.main.ServerRunner;
import software.amazon.dynamodb.services.local.server.DynamoDBProxyServer;

@Configuration
@Profile("local")
public class DynamoDbLocalServerConfig {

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
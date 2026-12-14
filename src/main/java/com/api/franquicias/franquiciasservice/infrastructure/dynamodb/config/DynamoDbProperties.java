package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.dynamodb")
public class DynamoDbProperties {

    private String tableName;
    private String region;
    private URI endpoint;
    private boolean local;
}
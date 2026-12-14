package com.api.franquicias.franquiciasservice.infrastructure.dynamodb;

import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.config.DynamoDbProperties;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model.BranchItem;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model.FranchiseItem;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model.ProductItem;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = "app.dynamodb.endpoint=http://localhost:18001")
@ActiveProfiles("local")
class DynamoDbLocalDataInitializerTest {

    @Autowired
    private DynamoDbEnhancedClient enhancedClient;

    @Autowired
    private DynamoDbProperties properties;

    @Test
    void loadsFranchiseBranchAndProductFromCsv() {
        FranchiseItem franchise = enhancedClient.table(
                        properties.getTableName(),
                        TableSchema.fromBean(FranchiseItem.class))
                .getItem(Key.builder()
                        .partitionValue("FRANCHISE#franquicia-cafeteria-centro")
                        .sortValue("METADATA")
                        .build());

        BranchItem branch = enhancedClient.table(
                        properties.getTableName(),
                        TableSchema.fromBean(BranchItem.class))
                .getItem(Key.builder()
                        .partitionValue("FRANCHISE#franquicia-cafeteria-centro")
                        .sortValue("BRANCH#sucursal-centro")
                        .build());

        ProductItem product = enhancedClient.table(
                        properties.getTableName(),
                        TableSchema.fromBean(ProductItem.class))
                .getItem(Key.builder()
                        .partitionValue("BRANCH#sucursal-centro")
                        .sortValue("PRODUCT#cafe-molido")
                        .build());

        assertThat(franchise).isNotNull();
        assertThat(franchise.getName()).isEqualTo("Cafeterías El Buen Café");

        assertThat(branch).isNotNull();
        assertThat(branch.getName()).isEqualTo("Sucursal Centro");

        assertThat(product).isNotNull();
        assertThat(product.getName()).isEqualTo("Café molido");
        assertThat(product.getStock()).isEqualTo(35);
    }
}
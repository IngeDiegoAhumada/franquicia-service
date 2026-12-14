package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.repository;

import com.api.franquicias.franquiciasservice.domain.Product;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.config.DynamoDbProperties;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.mapper.ProductMapper;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model.ProductItem;
import com.api.franquicias.franquiciasservice.repository.ProductRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

@Repository
public class DynamoDbProductRepository implements ProductRepository {

    private static final String FRANCHISE_INDEX = "GSI1";

    private final DynamoDbAsyncTable<ProductItem> table;
    private final ProductMapper mapper;

    public DynamoDbProductRepository(
            DynamoDbEnhancedAsyncClient enhancedClient,
            DynamoDbProperties properties,
            ProductMapper mapper) {
        this.table = enhancedClient.table(
                properties.getTableName(),
                TableSchema.fromBean(ProductItem.class));
        this.mapper = mapper;
    }

    @Override
    public Mono<Product> save(Product product) {
        ProductItem item = mapper.toItem(product);

        return Mono.defer(() -> Mono.fromFuture(table.putItem(item))
                .thenReturn(mapper.toDomain(item)));
    }

    @Override
    public Mono<Product> findById(String branchId, String productId) {
        Key key = Key.builder()
                .partitionValue("BRANCH#" + branchId)
                .sortValue("PRODUCT#" + productId)
                .build();

        return Mono.defer(() -> Mono.fromFuture(table.getItem(key)))
                .map(mapper::toDomain);
    }

    @Override
    public Flux<Product> findByBranchId(String branchId) {
        QueryConditional condition = QueryConditional.keyEqualTo(Key.builder()
                .partitionValue("BRANCH#" + branchId)
                .build());

        return Flux.defer(() -> Flux.from(table.query(condition).items()))
                .map(mapper::toDomain);
    }

    @Override
    public Flux<Product> findByFranchiseId(String franchiseId) {
        QueryConditional condition = QueryConditional.keyEqualTo(Key.builder()
                .partitionValue("FRANCHISE#" + franchiseId)
                .build());

        return Flux.defer(() -> Flux.from(
                                table.index(FRANCHISE_INDEX).query(condition))
                        .flatMapIterable(Page::items))
                .map(mapper::toDomain);
    }

    @Override
    public Mono<Void> deleteById(String branchId, String productId) {
        Key key = Key.builder()
                .partitionValue("BRANCH#" + branchId)
                .sortValue("PRODUCT#" + productId)
                .build();

        return Mono.defer(() -> Mono.fromFuture(table.deleteItem(key)))
                .then();
    }
}
package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.repository;

import com.api.franquicias.franquiciasservice.domain.Franchise;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.config.DynamoDbProperties;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.mapper.FranchiseMapper;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model.FranchiseItem;
import com.api.franquicias.franquiciasservice.repository.FranchiseRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

@Repository
public class DynamoDbFranchiseRepository implements FranchiseRepository {

    private final DynamoDbAsyncTable<FranchiseItem> table;
    private final FranchiseMapper mapper;

    public DynamoDbFranchiseRepository(
            DynamoDbEnhancedAsyncClient enhancedClient,
            DynamoDbProperties properties,
            FranchiseMapper mapper) {
        this.table = enhancedClient.table(
                properties.getTableName(),
                TableSchema.fromBean(FranchiseItem.class));
        this.mapper = mapper;
    }

    @Override
    public Mono<Franchise> save(Franchise franchise) {
        FranchiseItem item = mapper.toItem(franchise);

        return Mono.defer(() -> Mono.fromFuture(table.putItem(item))
                .thenReturn(mapper.toDomain(item)));
    }

    @Override
    public Mono<Franchise> findById(String franchiseId) {
        Key key = Key.builder()
                .partitionValue("FRANCHISE#" + franchiseId)
                .sortValue("METADATA")
                .build();

        return Mono.defer(() -> Mono.fromFuture(table.getItem(key)))
                .map(mapper::toDomain);
    }

    @Override
    public Mono<Franchise> updateName(String franchiseId, String name) {
        return findById(franchiseId)
                .flatMap(franchise -> save(Franchise.builder()
                        .id(franchise.getId())
                        .name(name)
                        .build()));
    }
}
package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.repository;

import com.api.franquicias.franquiciasservice.domain.Branch;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.config.DynamoDbProperties;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.mapper.BranchMapper;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model.BranchItem;
import com.api.franquicias.franquiciasservice.repository.BranchRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

@Repository
public class DynamoDbBranchRepository implements BranchRepository {

    private final DynamoDbAsyncTable<BranchItem> table;
    private final BranchMapper mapper;

    public DynamoDbBranchRepository(
            DynamoDbEnhancedAsyncClient enhancedClient,
            DynamoDbProperties properties,
            BranchMapper mapper) {
        this.table = enhancedClient.table(
                properties.getTableName(),
                TableSchema.fromBean(BranchItem.class));
        this.mapper = mapper;
    }

    @Override
    public Mono<Branch> save(Branch branch) {
        BranchItem item = mapper.toItem(branch);

        return Mono.defer(() -> Mono.fromFuture(table.putItem(item))
                .thenReturn(mapper.toDomain(item)));
    }

    @Override
    public Mono<Branch> findById(String franchiseId, String branchId) {
        Key key = Key.builder()
                .partitionValue("FRANCHISE#" + franchiseId)
                .sortValue("BRANCH#" + branchId)
                .build();

        return Mono.defer(() -> Mono.fromFuture(table.getItem(key)))
                .map(mapper::toDomain);
    }

    @Override
    public Flux<Branch> findByFranchiseId(String franchiseId) {
        QueryConditional condition = QueryConditional.sortBeginsWith(Key.builder()
                .partitionValue("FRANCHISE#" + franchiseId)
                .sortValue("BRANCH#")
                .build());

        return Flux.defer(() -> Flux.from(table.query(condition).items()))
                .map(mapper::toDomain);
    }

    @Override
    public Mono<Branch> updateName(String franchiseId, String branchId, String name) {
        return findById(franchiseId, branchId)
                .flatMap(branch -> save(Branch.builder()
                        .id(branch.getId())
                        .franchiseId(branch.getFranchiseId())
                        .name(name)
                        .build()));
    }
}
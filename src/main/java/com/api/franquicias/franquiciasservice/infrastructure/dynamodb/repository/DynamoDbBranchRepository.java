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

/**
 * DynamoDbBranchRepository
 *
 * @author Diego Ahumada
 *
 * Implementa el acceso reactivo a sucursales almacenadas en DynamoDB.
 */
@Repository
public class DynamoDbBranchRepository implements BranchRepository {

    /** Tabla tipada que ejecuta consultas asíncronas de sucursales. */
    private final DynamoDbAsyncTable<BranchItem> table;
    /** Conversor entre los elementos persistidos y las sucursales del dominio. */
    private final BranchMapper mapper;

    /**
     * Inicializa la tabla tipada y el conversor empleados por el repositorio.
     *
     * @param enhancedClient cliente asíncrono mejorado de DynamoDB
     * @param properties configuración que aporta el nombre de la tabla
     * @param mapper conversor de sucursales
     */
    public DynamoDbBranchRepository(
            DynamoDbEnhancedAsyncClient enhancedClient,
            DynamoDbProperties properties,
            BranchMapper mapper) {
        this.table = enhancedClient.table(
                properties.getTableName(),
                TableSchema.fromBean(BranchItem.class));
        this.mapper = mapper;
    }

    /**
     * Persiste una sucursal y emite el dominio tras completar la escritura.
     *
     * @param branch sucursal por guardar
     * @return un {@link Mono} diferido que emite la sucursal persistida
     */
    @Override
    public Mono<Branch> save(Branch branch) {
        BranchItem item = mapper.toItem(branch);

        return Mono.defer(() -> Mono.fromFuture(table.putItem(item))
                .thenReturn(mapper.toDomain(item)));
    }

    /**
     * Lee una sucursal mediante su clave compuesta por franquicia y sucursal.
     *
     * @param franchiseId identificador de la franquicia
     * @param branchId identificador de la sucursal
     * @return un {@link Mono} con la sucursal, o vacío si no existe
     */
    @Override
    public Mono<Branch> findById(String franchiseId, String branchId) {
        Key key = Key.builder()
                .partitionValue("FRANCHISE#" + franchiseId)
                .sortValue("BRANCH#" + branchId)
                .build();

        return Mono.defer(() -> Mono.fromFuture(table.getItem(key)))
                .map(mapper::toDomain);
    }

    /**
     * Consulta las claves de sucursal bajo la partición de una franquicia.
     *
     * @param franchiseId identificador de la franquicia
     * @return un {@link Flux} que emite las sucursales encontradas
     */
    @Override
    public Flux<Branch> findByFranchiseId(String franchiseId) {
        QueryConditional condition = QueryConditional.sortBeginsWith(Key.builder()
                .partitionValue("FRANCHISE#" + franchiseId)
                .sortValue("BRANCH#")
                .build());

        return Flux.defer(() -> Flux.from(table.query(condition).items()))
                .map(mapper::toDomain);
    }

    /**
     * Lee la sucursal, cambia su nombre y la persiste de nuevo.
     *
     * @param franchiseId identificador de la franquicia
     * @param branchId identificador de la sucursal
     * @param name nuevo nombre
     * @return un {@link Mono} con la sucursal actualizada, o vacío si no existe
     */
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
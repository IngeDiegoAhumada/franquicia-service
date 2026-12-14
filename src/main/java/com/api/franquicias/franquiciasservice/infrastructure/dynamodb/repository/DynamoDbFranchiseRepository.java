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

/**
 * DynamoDbFranchiseRepository
 *
 * @author Diego Ahumada
 *
 * Implementa el acceso reactivo a franquicias almacenadas en DynamoDB.
 */
@Repository
public class DynamoDbFranchiseRepository implements FranchiseRepository {

    /** Tabla tipada que ejecuta consultas asíncronas de franquicias. */
    private final DynamoDbAsyncTable<FranchiseItem> table;
    /** Conversor entre elementos persistidos y franquicias de dominio. */
    private final FranchiseMapper mapper;

    /**
     * Inicializa la tabla tipada y el conversor empleados por el repositorio.
     *
     * @param enhancedClient cliente asíncrono mejorado de DynamoDB
     * @param properties configuración que aporta el nombre de la tabla
     * @param mapper conversor de franquicias
     */
    public DynamoDbFranchiseRepository(
            DynamoDbEnhancedAsyncClient enhancedClient,
            DynamoDbProperties properties,
            FranchiseMapper mapper) {
        this.table = enhancedClient.table(
                properties.getTableName(),
                TableSchema.fromBean(FranchiseItem.class));
        this.mapper = mapper;
    }

    /**
     * Persiste una franquicia y emite el dominio tras completar la escritura.
     *
     * @param franchise franquicia por guardar
     * @return un {@link Mono} diferido que emite la franquicia persistida
     */
    @Override
    public Mono<Franchise> save(Franchise franchise) {
        FranchiseItem item = mapper.toItem(franchise);

        return Mono.defer(() -> Mono.fromFuture(table.putItem(item))
                .thenReturn(mapper.toDomain(item)));
    }

    /**
     * Lee los metadatos de una franquicia mediante su identificador.
     *
     * @param franchiseId identificador de la franquicia
     * @return un {@link Mono} con la franquicia, o vacío si no existe
     */
    @Override
    public Mono<Franchise> findById(String franchiseId) {
        Key key = Key.builder()
                .partitionValue("FRANCHISE#" + franchiseId)
                .sortValue("METADATA")
                .build();

        return Mono.defer(() -> Mono.fromFuture(table.getItem(key)))
                .map(mapper::toDomain);
    }

    /**
     * Lee una franquicia, cambia su nombre y persiste el resultado.
     *
     * @param franchiseId identificador de la franquicia
     * @param name nuevo nombre
     * @return un {@link Mono} con la franquicia actualizada, o vacío si no existe
     */
    @Override
    public Mono<Franchise> updateName(String franchiseId, String name) {
        return findById(franchiseId)
                .flatMap(franchise -> save(Franchise.builder()
                        .id(franchise.getId())
                        .name(name)
                        .build()));
    }
}
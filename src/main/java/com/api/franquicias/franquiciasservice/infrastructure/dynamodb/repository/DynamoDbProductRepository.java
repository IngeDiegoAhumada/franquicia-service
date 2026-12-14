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

/**
 * DynamoDbProductRepository
 *
 * @author Diego Ahumada
 *
 * Implementa el acceso reactivo a productos almacenados en DynamoDB.
 */
@Repository
public class DynamoDbProductRepository implements ProductRepository {

    /** Índice secundario global que permite consultar productos por franquicia. */
    private static final String FRANCHISE_INDEX = "GSI1";

    /** Tabla tipada que ejecuta las operaciones asíncronas sobre productos. */
    private final DynamoDbAsyncTable<ProductItem> table;
    /** Conversor entre los elementos persistidos y los productos de dominio. */
    private final ProductMapper mapper;

    /**
     * Inicializa la tabla tipada y el conversor empleados por el repositorio.
     *
     * @param enhancedClient cliente asíncrono mejorado de DynamoDB
     * @param properties configuración que aporta el nombre de la tabla
     * @param mapper conversor de productos
     */
    public DynamoDbProductRepository(
            DynamoDbEnhancedAsyncClient enhancedClient,
            DynamoDbProperties properties,
            ProductMapper mapper) {
        this.table = enhancedClient.table(
                properties.getTableName(),
                TableSchema.fromBean(ProductItem.class));
        this.mapper = mapper;
    }

    /**
     * Persiste un producto y emite el dominio tras completar la escritura.
     *
     * @param product producto por guardar
     * @return un {@link Mono} diferido que emite el producto persistido
     */
    @Override
    public Mono<Product> save(Product product) {
        ProductItem item = mapper.toItem(product);

        return Mono.defer(() -> Mono.fromFuture(table.putItem(item))
                .thenReturn(mapper.toDomain(item)));
    }

    /**
     * Lee un producto usando la sucursal y el identificador como clave compuesta.
     *
     * @param branchId identificador de la sucursal
     * @param productId identificador del producto
     * @return un {@link Mono} con el producto, o vacío si no existe
     */
    @Override
    public Mono<Product> findById(String branchId, String productId) {
        Key key = Key.builder()
                .partitionValue("BRANCH#" + branchId)
                .sortValue("PRODUCT#" + productId)
                .build();

        return Mono.defer(() -> Mono.fromFuture(table.getItem(key)))
                .map(mapper::toDomain);
    }

    /**
     * Consulta los productos de una sucursal mediante la clave de partición.
     *
     * @param branchId identificador de la sucursal
     * @return un {@link Flux} que emite los productos encontrados
     */
    @Override
    public Flux<Product> findByBranchId(String branchId) {
        QueryConditional condition = QueryConditional.keyEqualTo(Key.builder()
                .partitionValue("BRANCH#" + branchId)
                .build());

        return Flux.defer(() -> Flux.from(table.query(condition).items()))
                .map(mapper::toDomain);
    }

    /**
     * Consulta el índice secundario para reunir productos de una franquicia.
     *
     * @param franchiseId identificador de la franquicia
     * @return un {@link Flux} que emite los productos encontrados
     */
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

    /**
     * Elimina el elemento identificado por la sucursal y el producto.
     *
     * @param branchId identificador de la sucursal
     * @param productId identificador del producto
     * @return un {@link Mono} que completa cuando DynamoDB termina la eliminación
     */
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
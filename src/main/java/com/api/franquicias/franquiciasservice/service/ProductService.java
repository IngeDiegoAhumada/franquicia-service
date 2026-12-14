package com.api.franquicias.franquiciasservice.service;

import com.api.franquicias.franquiciasservice.domain.Product;
import com.api.franquicias.franquiciasservice.repository.ProductRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * ProductService
 *
 * @author Diego Ahumada
 *
 * Coordina las operaciones de negocio del catálogo e inventario de productos.
 */
@Service
public class ProductService {

    /** Repositorio que almacena y consulta los productos. */
    private final ProductRepository productRepository;
    /** Servicio que permite verificar la sucursal antes de guardar productos. */
    private final BranchService branchService;

    /**
     * Crea el servicio con las dependencias de productos y sucursales.
     *
     * @param productRepository acceso a los datos de producto
     * @param branchService servicio para validar sucursales
     */
    public ProductService(
            ProductRepository productRepository,
            BranchService branchService) {
        this.productRepository = productRepository;
        this.branchService = branchService;
    }

    /**
     * Guarda un producto si la sucursal asociada existe y asigna un identificador
     * cuando el producto aún no tiene uno.
     *
     * @param product datos del producto por crear
     * @return un {@link Mono} con el producto guardado, o vacío si no existe la sucursal
     */
    public Mono<Product> create(Product product) {
        return branchService.findById(product.getFranchiseId(), product.getBranchId())
                .flatMap(branch -> {
                    Product productToSave = Product.builder()
                            .id(product.getId() == null || product.getId().isBlank()
                                    ? UUID.randomUUID().toString()
                                    : product.getId())
                            .franchiseId(branch.getFranchiseId())
                            .branchId(branch.getId())
                            .name(product.getName())
                            .description(product.getDescription())
                            .stock(product.getStock())
                            .price(product.getPrice())
                            .status(product.getStatus())
                            .build();

                    return productRepository.save(productToSave);
                });
    }

    /**
     * Busca un producto dentro de una sucursal.
     *
     * @param branchId identificador de la sucursal
     * @param productId identificador del producto
     * @return un {@link Mono} con el producto, o vacío si no existe
     */
    public Mono<Product> findById(String branchId, String productId) {
        return productRepository.findById(branchId, productId);
    }

    /**
     * Lista los productos registrados en una sucursal.
     *
     * @param branchId identificador de la sucursal
     * @return un {@link Flux} que emite los productos encontrados
     */
    public Flux<Product> findByBranchId(String branchId) {
        return productRepository.findByBranchId(branchId);
    }

    /**
     * Lista los productos pertenecientes a una franquicia.
     *
     * @param franchiseId identificador de la franquicia
     * @return un {@link Flux} que emite los productos de sus sucursales
     */
    public Flux<Product> findByFranchiseId(String franchiseId) {
        return productRepository.findByFranchiseId(franchiseId);
    }

    /**
     * Elimina un producto de una sucursal.
     *
     * @param branchId identificador de la sucursal
     * @param productId identificador del producto
     * @return un {@link Mono} que completa cuando termina la eliminación
     */
    public Mono<Void> deleteById(String branchId, String productId) {
        return productRepository.deleteById(branchId, productId);
    }

    /**
     * Actualiza solo el nombre y conserva el resto de los datos del producto.
     *
     * @param branchId identificador de la sucursal
     * @param productId identificador del producto
     * @param name nuevo nombre
     * @return un {@link Mono} con el producto actualizado, o vacío si no existe
     */
    public Mono<Product> updateName(String branchId, String productId, String name) {
        return productRepository.findById(branchId, productId)
                .flatMap(product -> productRepository.save(Product.builder()
                        .id(product.getId())
                        .franchiseId(product.getFranchiseId())
                        .branchId(product.getBranchId())
                        .name(name)
                        .description(product.getDescription())
                        .stock(product.getStock())
                        .price(product.getPrice())
                        .status(product.getStatus())
                        .build()));
    }
}
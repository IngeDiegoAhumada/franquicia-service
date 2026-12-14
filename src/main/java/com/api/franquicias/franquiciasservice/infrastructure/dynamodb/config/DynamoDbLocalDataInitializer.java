package com.api.franquicias.franquiciasservice.infrastructure.dynamodb.config;

import com.api.franquicias.franquiciasservice.domain.Branch;
import com.api.franquicias.franquiciasservice.domain.Franchise;
import com.api.franquicias.franquiciasservice.domain.Product;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.mapper.BranchMapper;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.mapper.FranchiseMapper;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.mapper.ProductMapper;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model.BranchItem;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model.FranchiseItem;
import com.api.franquicias.franquiciasservice.infrastructure.dynamodb.model.ProductItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * DynamoDbLocalDataInitializer
 *
 * @author Diego Ahumada
 *
 * Carga datos de ejemplo desde el CSV al iniciar la aplicación con el perfil local.
 */
@Component
@Profile("local")
@Order(2)
public class DynamoDbLocalDataInitializer implements ApplicationRunner {

    /** Logger para informar la carga de datos locales. */
    private static final Logger LOGGER =
            LoggerFactory.getLogger(DynamoDbLocalDataInitializer.class);

    /** Encabezados y orden de columnas esperados en el archivo de semilla. */
    private static final List<String> EXPECTED_HEADERS = List.of(
            "tipo", "id", "franchiseId", "branchId", "name",
            "description", "stock", "price", "status");

    /** Tabla tipada para consultar y guardar franquicias iniciales. */
    private final DynamoDbTable<FranchiseItem> franchiseTable;
    /** Tabla tipada para consultar y guardar sucursales iniciales. */
    private final DynamoDbTable<BranchItem> branchTable;
    /** Tabla tipada para consultar y guardar productos iniciales. */
    private final DynamoDbTable<ProductItem> productTable;
    /** Conversor de franquicias para transformar las filas CSV al esquema persistente. */
    private final FranchiseMapper franchiseMapper;
    /** Conversor de sucursales para transformar las filas CSV al esquema persistente. */
    private final BranchMapper branchMapper;
    /** Conversor de productos para transformar las filas CSV al esquema persistente. */
    private final ProductMapper productMapper;

    /**
     * Prepara las tablas tipadas y los conversores usados durante la carga local.
     *
     * @param enhancedClient cliente mejorado síncrono de DynamoDB
     * @param properties propiedades que definen la tabla
     * @param franchiseMapper conversor de franquicias
     * @param branchMapper conversor de sucursales
     * @param productMapper conversor de productos
     */
    public DynamoDbLocalDataInitializer(
            DynamoDbEnhancedClient enhancedClient,
            DynamoDbProperties properties,
            FranchiseMapper franchiseMapper,
            BranchMapper branchMapper,
            ProductMapper productMapper) {
        String tableName = properties.getTableName();

        this.franchiseTable = enhancedClient.table(
                tableName, TableSchema.fromBean(FranchiseItem.class));
        this.branchTable = enhancedClient.table(
                tableName, TableSchema.fromBean(BranchItem.class));
        this.productTable = enhancedClient.table(
                tableName, TableSchema.fromBean(ProductItem.class));
        this.franchiseMapper = franchiseMapper;
        this.branchMapper = branchMapper;
        this.productMapper = productMapper;
    }

    /**
     * Lee las filas de semilla y crea cada entidad según su tipo.
     *
     * @param args argumentos de inicio de la aplicación (no se utilizan)
     * @throws IOException si no se puede leer el archivo de datos
     */
    @Override
    public void run(ApplicationArguments args) throws IOException {
        List<SeedRow> rows = readRows();

        for (SeedRow row : rows) {
            switch (row.type()) {
                case "franquicia" -> seedFranchise(row);
                case "sucursal" -> seedBranch(row);
                case "producto" -> seedProduct(row);
                default -> throw new IllegalStateException(
                        "Tipo desconocido en data/local-seed.csv, línea "
                                + row.lineNumber() + ": " + row.type());
            }
        }

        LOGGER.info("Datos locales cargados desde data/local-seed.csv");
    }

    /**
     * Lee, valida y convierte las filas no vacías del CSV de datos locales.
     *
     * @return filas de semilla en el orden del archivo
     * @throws IOException si ocurre un error de lectura
     * @throws IllegalStateException si el archivo o sus encabezados contienen errores
     */
    private List<SeedRow> readRows() throws IOException {
        ClassPathResource resource = new ClassPathResource("data/local-seed.csv");

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null) {
                throw new IllegalStateException("El archivo local-seed.csv está vacío");
            }

            List<String> headers = parseCsvLine(header.replace("\uFEFF", ""));
            if (!headers.equals(EXPECTED_HEADERS)) {
                throw new IllegalStateException(
                        "Encabezados inválidos en data/local-seed.csv. Esperados: "
                                + String.join(",", EXPECTED_HEADERS));
            }

            List<SeedRow> rows = new ArrayList<>();
            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }

                try {
                    List<String> values = parseCsvLine(line);
                    if (values.size() != EXPECTED_HEADERS.size()) {
                        throw new IllegalArgumentException(
                                "se esperaban " + EXPECTED_HEADERS.size()
                                        + " columnas y se encontraron " + values.size());
                    }
                    rows.add(new SeedRow(values, lineNumber));
                } catch (IllegalArgumentException exception) {
                    throw new IllegalStateException(
                            "Fila inválida en data/local-seed.csv, línea " + lineNumber
                                    + ": " + exception.getMessage(),
                            exception);
                }
            }

            return rows;
        }
    }

    /** Construye y guarda la franquicia representada por la fila indicada si falta. */
    private void seedFranchise(SeedRow row) {
        Franchise franchise = Franchise.builder()
                .id(row.required(1, "id"))
                .name(row.required(4, "name"))
                .build();
        FranchiseItem item = franchiseMapper.toItem(franchise);
        Key key = Key.builder()
                .partitionValue(item.getPk())
                .sortValue(item.getSk())
                .build();

        seedIfMissing(franchiseTable, key, item);
    }

    /** Construye y guarda la sucursal representada por la fila indicada si falta. */
    private void seedBranch(SeedRow row) {
        Branch branch = Branch.builder()
                .id(row.required(1, "id"))
                .franchiseId(row.required(2, "franchiseId"))
                .name(row.required(4, "name"))
                .build();
        BranchItem item = branchMapper.toItem(branch);
        Key key = Key.builder()
                .partitionValue(item.getPk())
                .sortValue(item.getSk())
                .build();

        seedIfMissing(branchTable, key, item);
    }

    /** Construye y guarda el producto representado por la fila indicada si falta. */
    private void seedProduct(SeedRow row) {
        Product product = Product.builder()
                .id(row.required(1, "id"))
                .franchiseId(row.required(2, "franchiseId"))
                .branchId(row.required(3, "branchId"))
                .name(row.required(4, "name"))
                .description(row.required(5, "description"))
                .stock(Integer.parseInt(row.required(6, "stock")))
                .price(new BigDecimal(row.required(7, "price")))
                .status(row.required(8, "status"))
                .build();
        ProductItem item = productMapper.toItem(product);
        Key key = Key.builder()
                .partitionValue(item.getPk())
                .sortValue(item.getSk())
                .build();

        seedIfMissing(productTable, key, item);
    }

    /**
     * Inserta el elemento solo cuando la clave aún no devuelve un registro existente.
     *
     * @param table tabla tipada donde comprobar y guardar el elemento
     * @param key clave compuesta que identifica al elemento
     * @param item elemento que se inserta si no existe
     * @param <T> tipo de elemento de la tabla
     */
    private <T> void seedIfMissing(DynamoDbTable<T> table, Key key, T item) {
        if (table.getItem(key) == null) {
            table.putItem(item);
        }
    }

    /**
     * Divide una línea CSV y resuelve comillas y comillas escapadas sin separar
     * las comas que forman parte de un campo entrecomillado.
     *
     * @param line línea de texto CSV
     * @return valores de las columnas en el orden de entrada
     * @throws IllegalArgumentException si las comillas o los separadores son inválidos
     */
    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean afterClosingQuote = false;

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);

            if (inQuotes) {
                if (current == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                        afterClosingQuote = true;
                    }
                } else {
                    field.append(current);
                }
            } else if (afterClosingQuote) {
                if (current != ',') {
                    throw new IllegalArgumentException(
                            "carácter inesperado después de un campo entre comillas");
                }
                fields.add(field.toString());
                field.setLength(0);
                afterClosingQuote = false;
            } else if (current == ',') {
                fields.add(field.toString());
                field.setLength(0);
            } else if (current == '"') {
                if (field.length() != 0) {
                    throw new IllegalArgumentException(
                            "comilla en una posición inválida");
                }
                inQuotes = true;
            } else {
                field.append(current);
            }
        }

        if (inQuotes) {
            throw new IllegalArgumentException("campo entre comillas sin cerrar");
        }

        fields.add(field.toString());
        return fields;
    }

    /**
     * SeedRow
     *
     * @author Diego Ahumada
     *
     * Fila ya separada del CSV con su ubicación para contextualizar errores.
     *
     * @param values valores de columnas de la fila
     * @param lineNumber número de línea original, incluyendo el encabezado
     */
    private record SeedRow(List<String> values, int lineNumber) {

        /** Obtiene el tipo de entidad definido en la primera columna. */
        private String type() {
            return required(0, "tipo");
        }

        /**
         * Obtiene y valida una columna obligatoria de la fila.
         *
         * @param index índice de la columna en la lista de valores
         * @param column nombre de la columna para informar errores
         * @return valor sin espacios iniciales ni finales
         * @throws IllegalArgumentException si el valor está vacío
         */
        private String required(int index, String column) {
            String value = values.get(index).trim();
            if (value.isEmpty()) {
                throw new IllegalArgumentException(
                        "la columna " + column + " no puede estar vacía");
            }
            return value;
        }
    }
}
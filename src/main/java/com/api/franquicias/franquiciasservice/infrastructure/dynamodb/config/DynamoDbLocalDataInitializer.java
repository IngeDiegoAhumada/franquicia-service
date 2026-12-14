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

@Component
@Profile("local")
@Order(2)
public class DynamoDbLocalDataInitializer implements ApplicationRunner {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(DynamoDbLocalDataInitializer.class);

    private static final List<String> EXPECTED_HEADERS = List.of(
            "tipo", "id", "franchiseId", "branchId", "name",
            "description", "stock", "price", "status");

    private final DynamoDbTable<FranchiseItem> franchiseTable;
    private final DynamoDbTable<BranchItem> branchTable;
    private final DynamoDbTable<ProductItem> productTable;
    private final FranchiseMapper franchiseMapper;
    private final BranchMapper branchMapper;
    private final ProductMapper productMapper;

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

    private <T> void seedIfMissing(DynamoDbTable<T> table, Key key, T item) {
        if (table.getItem(key) == null) {
            table.putItem(item);
        }
    }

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

    private record SeedRow(List<String> values, int lineNumber) {

        private String type() {
            return required(0, "tipo");
        }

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
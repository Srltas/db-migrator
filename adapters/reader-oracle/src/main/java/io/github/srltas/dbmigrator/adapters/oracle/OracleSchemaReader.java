package io.github.srltas.dbmigrator.adapters.oracle;

import io.github.srltas.dbmigrator.core.model.DatabaseSchema;
import io.github.srltas.dbmigrator.core.port.SchemaReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Oracle RDBMS schema reader implementation.
 * This class orchestrates multiple ObjectReader strategies across multiple schemas.
 */
public class OracleSchemaReader implements SchemaReader {

    private final DbConfig dbConfig;
    private final List<ObjectReader> objectReaders;

    public OracleSchemaReader(DbConfig dbConfig) {
        this.dbConfig = dbConfig;
        this.objectReaders = Stream.of(
                new TableReader(),
                new ViewReader()
        ).collect(Collectors.toList());
    }

    @Override
    public DatabaseSchema readSchema() {
        DatabaseSchema schema = new DatabaseSchema();
        try (Connection connection = DriverManager.getConnection(dbConfig.url(), dbConfig.user(), dbConfig.password())) {
            // Loop through each configured schema
            for (String schemaName : dbConfig.schemas()) {
                // Execute each reader for the current schema
                for (ObjectReader reader : objectReaders) {
                    schema.addObjects(reader.read(connection, schemaName));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to read database schema from Oracle", e);
        }
        return schema;
    }
}

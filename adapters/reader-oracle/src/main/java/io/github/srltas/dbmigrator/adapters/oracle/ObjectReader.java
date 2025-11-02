package io.github.srltas.dbmigrator.adapters.oracle;

import io.github.srltas.dbmigrator.core.model.CatalogElement;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * A strategy interface for reading a specific type of database object (e.g., tables, views).
 * Each implementation is responsible for fetching one kind of object from the database.
 */
public interface ObjectReader {

    /**
     * Reads a list of schema objects from the database for a specific schema.
     *
     * @param connection the JDBC connection to use.
     * @param schema     the name of the schema to read objects from.
     * @return a list of schema objects.
     * @throws SQLException if a database access error occurs.
     */
    List<? extends CatalogElement> read(Connection connection, String schema) throws SQLException;
}

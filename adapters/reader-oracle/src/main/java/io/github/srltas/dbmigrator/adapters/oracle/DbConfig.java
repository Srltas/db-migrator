package io.github.srltas.dbmigrator.adapters.oracle;

import java.util.List;

/**
 * Configuration for the database connection and target schemas.
 *
 * @param url        JDBC URL (e.g., jdbc:oracle:thin:@localhost:1521:XE)
 * @param user       Database user name.
 * @param password   Database password.
 * @param schemas    List of schema names to be migrated. If empty, might imply migrating the user's own schema.
 */
public record DbConfig(String url, String user, String password, List<String> schemas) {
}

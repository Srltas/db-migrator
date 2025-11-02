package io.github.srltas.dbmigrator.adapters.oracle;

import io.github.srltas.dbmigrator.core.model.PrimaryKey;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads primary key metadata for a specific table.
 */
public class PrimaryKeyReader {

    public PrimaryKey read(Connection connection, String schema, String tableName) throws SQLException {
        String sql = "SELECT A.CONSTRAINT_NAME, B.COLUMN_NAME " +
                     "FROM ALL_CONSTRAINTS A, ALL_CONS_COLUMNS B " +
                     "WHERE A.CONSTRAINT_NAME = B.CONSTRAINT_NAME " +
                     "AND A.CONSTRAINT_TYPE = 'P' " +
                     "AND A.OWNER = ? AND A.TABLE_NAME = ?";

        String constraintName = null;
        List<String> pkColumns = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, schema);
            ps.setString(2, tableName);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                if (constraintName == null) {
                    constraintName = rs.getString("CONSTRAINT_NAME");
                }
                pkColumns.add(rs.getString("COLUMN_NAME"));
            }
        }

        if (constraintName != null) {
            return new PrimaryKey(schema, constraintName, tableName, pkColumns);
        }
        return null; // No primary key found
    }
}

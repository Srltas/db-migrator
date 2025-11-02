package io.github.srltas.dbmigrator.adapters.oracle;

import io.github.srltas.dbmigrator.core.model.Column;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads column metadata for a specific table.
 */
public class ColumnReader {

    public List<Column> read(Connection connection, String owner, String tableName) throws SQLException {
        List<Column> columns = new ArrayList<>();
        String sql = "SELECT COLUMN_NAME, DATA_TYPE, DATA_LENGTH, DATA_PRECISION, DATA_SCALE, NULLABLE, DATA_DEFAULT " +
                     "FROM ALL_TAB_COLUMNS " +
                     "WHERE OWNER = ? AND TABLE_NAME = ? ORDER BY COLUMN_ID";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, owner);
            ps.setString(2, tableName);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                columns.add(new Column(
                    rs.getString("COLUMN_NAME"),
                    rs.getString("DATA_TYPE"), // Type mapping would be needed here
                    rs.getInt("DATA_LENGTH"),
                    rs.getInt("DATA_PRECISION"),
                    rs.getInt("DATA_SCALE"),
                    "Y".equals(rs.getString("NULLABLE")),
                    false, // PK info is handled by PrimaryKeyReader
                    rs.getString("DATA_DEFAULT")
                ));
            }
        }
        return columns;
    }
}
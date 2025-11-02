package io.github.srltas.dbmigrator.adapters.oracle;

import io.github.srltas.dbmigrator.core.model.Column;
import io.github.srltas.dbmigrator.core.model.PrimaryKey;
import io.github.srltas.dbmigrator.core.model.Table;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TableReader implements ObjectReader {

    private final ColumnReader columnReader;
    private final PrimaryKeyReader primaryKeyReader;

    public TableReader() {
        this.columnReader = new ColumnReader();
        this.primaryKeyReader = new PrimaryKeyReader();
    }

    @Override
    public List<Table> read(Connection connection, String schema) throws SQLException {
        String sql = "SELECT table_name FROM all_tables WHERE owner = ?";
        List<Table> tables = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, schema);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String tableName = rs.getString("table_name");

                List<Column> columns = columnReader.read(connection, schema, tableName);
                Table table = new Table(schema, tableName, columns);

                PrimaryKey primaryKey = primaryKeyReader.read(connection, schema, tableName);
                if (primaryKey != null) {
                    table.setPrimaryKey(primaryKey);
                }
                tables.add(table);
            }
        }
        return tables;
    }
}

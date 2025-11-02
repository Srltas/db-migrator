package io.github.srltas.dbmigrator.adapters.cubrid;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import io.github.srltas.dbmigrator.core.model.Column;
import io.github.srltas.dbmigrator.core.model.DatabaseSchema;
import io.github.srltas.dbmigrator.core.model.Table;
import io.github.srltas.dbmigrator.core.model.View;
import io.github.srltas.dbmigrator.core.port.SyntaxConverter;

/**
 * 중간 표준 모델을 CUBRID 문법의 DDL로 변환하는 SyntaxConvertor의 구현체
 */
public class CubridSyntaxConverter implements SyntaxConverter {

    @Override
    public List<String> convertTable(DatabaseSchema schema) {
        List<String> ddlScripts = new ArrayList<>();
        for (Table table : schema.getTables()) {
            ddlScripts.add(createTableDdl(table));
        }
        return ddlScripts;
    }

    @Override
    public List<String> convertView(DatabaseSchema schema) {
        List<String> ddlScripts = new ArrayList<>();
        for (View view : schema.getViews()) {
            ddlScripts.add(createViewDdl(view));
        }
        return ddlScripts;
    }

    private String createTableDdl(Table table) {
        StringBuilder ddl = new StringBuilder();
        ddl.append("CREATE TABLE \"").append(table.getName()).append("\" (\n");

        String columnDefinitions = table.getColumns().stream()
            .map(this::createColumnDefinition)
            .collect(Collectors.joining(",\n"));
        ddl.append(columnDefinitions);

        String primaryKeyDefinition = createPrimaryKeyDefinition(table);
        if (primaryKeyDefinition != null) {
            ddl.append(",\n").append(primaryKeyDefinition);
        }

        ddl.append("\n);");
        return ddl.toString();
    }

    private String createViewDdl(View view) {
        StringBuilder ddl = new StringBuilder();
        ddl.append("CREATE VIEW \"").append(view.getName()).append("\" (\n");

        String columnDefinitions = view.getColumns().stream()
            .map(this::createColumnDefinition).collect(Collectors.joining(",\n"));
        ddl.append(columnDefinitions);
        ddl.append("\n);");
        return ddl.toString();
    }

    private String createColumnDefinition(Column column) {
        StringBuilder colDef = new StringBuilder();
        colDef.append("    \"").append(column.getName()).append("\" ").append(mapToCubridDataType(column));

        if (column.getDefaultValue() != null && !column.getDefaultValue().trim().isEmpty()) {
            String defaultValue = column.getDefaultValue();
            if (isStringLiteral(column.getDataType())) {
                defaultValue = "'" + defaultValue + "'";
            }
            colDef.append(" DEFAULT ").append(defaultValue);
        }

        if (!column.isNullable()) {
            colDef.append(" NOT NULL");
        }

        return colDef.toString();
    }

    private boolean isStringLiteral(String dataType) {
        String upperDataType = dataType.toUpperCase();
        return upperDataType.contains("CHAR") || upperDataType.contains("STRING");
    }

    private String createPrimaryKeyDefinition(Table table) {
        List<String> pkColumns = table.getColumns().stream()
            .filter(Column::isPrimaryKey)
            .map(col -> "\"" + col.getName() + "\"")
            .collect(Collectors.toList());

        if (pkColumns.isEmpty()) {
            return null;
        }

        return "    CONSTRAINT \"pk_" + table.getName().toLowerCase() + "\" PRIMARY KEY (" + String.join(", ", pkColumns) + ")";
    }

    private String mapToCubridDataType(Column column) {
        switch (column.getDataType()) {
            case "VARCHAR2", "VARCHAR":
                return "VARCHAR(" + column.getLength() + ")";
            case "NUMBER":
                if (column.getPrecision() > 0) {
                    if (column.getScale() > 0) {
                        return "NUMERIC(" + column.getPrecision() + ", " + column.getScale() + ")";
                    } else {
                        return "NUMERIC(" + column.getPrecision() + ")";
                    }
                }
                return "INTEGER"; // 정밀도 정보가 없으면 기본 정수 타입으로 매핑
            case "DATETIME":
                return "DATETIME";
            case "CLOB":
                return "CLOB";
            default:
                // 매핑 규칙이 없는 경우, 일단 그대로 반환 (추후 확장 필요)
                return column.getDataType();
        }
    }
}

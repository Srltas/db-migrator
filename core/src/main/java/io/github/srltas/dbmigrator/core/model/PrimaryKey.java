package io.github.srltas.dbmigrator.core.model;

import java.util.List;

/**
 * Represents a primary key constraint.
 */
public class PrimaryKey implements CatalogElement {
    private final String schemaName;
    private final String constraintName;
    private final String tableName;
    private final List<String> columnNames;

    public PrimaryKey(String schemaName, String constraintName, String tableName, List<String> columnNames) {
        this.schemaName = schemaName;
        this.constraintName = constraintName;
        this.tableName = tableName;
        this.columnNames = columnNames;
    }

    @Override
    public String getSchemaName() {
        return schemaName;
    }

    @Override
    public ObjectType getObjectType() {
        return ObjectType.PRIMARY_KEY;
    }

    @Override
    public String getObjectIdentifier() {
        return schemaName + "_" + tableName + "_" + constraintName;
    }

    public String getTableName() {
        return tableName;
    }

    public List<String> getColumnNames() {
        return columnNames;
    }
}

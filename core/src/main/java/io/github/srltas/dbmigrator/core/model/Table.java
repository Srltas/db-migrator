package io.github.srltas.dbmigrator.core.model;

import java.util.List;

public class Table implements CatalogElement {
    private final String schemaName;
    private final String name;
    private final List<Column> columns;
    private PrimaryKey primaryKey; // Can be null if no PK

    public Table(String schemaName, String name, List<Column> columns) {
        this.schemaName = schemaName;
        this.name = name;
        this.columns = columns;
    }

    @Override
    public String getSchemaName() {
        return schemaName;
    }

    public String getName() {
        return name;
    }

    public List<Column> getColumns() {
        return columns;
    }

    public PrimaryKey getPrimaryKey() {
        return primaryKey;
    }

    public void setPrimaryKey(PrimaryKey primaryKey) {
        this.primaryKey = primaryKey;
    }

    @Override
    public ObjectType getObjectType() {
        return ObjectType.TABLE;
    }

    @Override
    public String getObjectIdentifier() {
        return schemaName + "_" + name;
    }
}

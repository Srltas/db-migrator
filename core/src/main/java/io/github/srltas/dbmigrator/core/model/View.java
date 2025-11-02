package io.github.srltas.dbmigrator.core.model;

import java.util.List;

public class View implements CatalogElement {
    private final String schemaName;
    private final String name;
    private final List<Column> columns;

    public View(String schemaName, String name, List<Column> columns) {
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

    @Override
    public ObjectType getObjectType() {
        return ObjectType.VIEW;
    }

    @Override
    public String getObjectIdentifier() {
        return schemaName + "_" + name;
    }
}

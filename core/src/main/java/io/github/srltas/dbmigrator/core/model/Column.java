package io.github.srltas.dbmigrator.core.model;

public class Column {
    private final String name;
    private final String dataType;
    private final int length;
    private final int precision;
    private final int scale;
    private final boolean isNullable;
    private final boolean isPrimaryKey;
    private final String defaultValue;

    public Column(String name, String dataType, int length, int precision, int scale, boolean isNullable, boolean isPrimaryKey, String defaultValue) {
        this.name = name;
        this.dataType = dataType;
        this.length = length;
        this.precision = precision;
        this.scale = scale;
        this.isNullable = isNullable;
        this.isPrimaryKey = isPrimaryKey;
        this.defaultValue = defaultValue;
    }

    public String getName() {
        return name;
    }

    public String getDataType() {
        return dataType;
    }

    public int getLength() {
        return length;
    }

    public int getPrecision() {
        return precision;
    }

    public int getScale() {
        return scale;
    }

    public boolean isNullable() {
        return isNullable;
    }

    public boolean isPrimaryKey() {
        return isPrimaryKey;
    }

    public String getDefaultValue() {
        return defaultValue;
    }
}

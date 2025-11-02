package io.github.srltas.dbmigrator.core.model;

/**
 * A common interface for all database catalog elements like tables, views, indexes, etc.
 * This allows for generic processing and storage within the DatabaseSchema.
 */
public interface CatalogElement {

    /**
     * @return The name of the schema this object belongs to.
     */
    String getSchemaName();

    /**
     * @return The specific type of the database object (e.g., TABLE, VIEW).
     */
    ObjectType getObjectType();

    /**
     * @return The name of the database object.
     */
    String getObjectIdentifier();
}

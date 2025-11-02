package io.github.srltas.dbmigrator.core.model;

/**
 * Enum defining the various types of database objects that can be part of a schema.
 */
public enum ObjectType {
    TABLE,
    VIEW,
    INDEX,
    SEQUENCE,
    PRIMARY_KEY,
    FOREIGN_KEY,
    TRIGGER,
    PROCEDURE,
    GRANT
}

package io.github.srltas.dbmigrator.core.artifact;

import io.github.srltas.dbmigrator.core.model.ObjectType;

public interface Artifact {
    ObjectType objectType();
    String schemaName();
    String objectName();
    String body();
}

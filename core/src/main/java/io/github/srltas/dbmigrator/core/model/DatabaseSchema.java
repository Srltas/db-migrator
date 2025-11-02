package io.github.srltas.dbmigrator.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class DatabaseSchema {

    private final Map<ObjectType, List<CatalogElement>> schemaObjects = new EnumMap<>(ObjectType.class);

    /**
     * Adds a list of schema objects to the schema.
     * The objects are grouped by their type.
     *
     * @param objects the list of schema objects to add.
     */
    public void addObjects(List<? extends CatalogElement> objects) {
        if (objects == null || objects.isEmpty()) {
            return;
        }
        for (CatalogElement object : objects) {
            if (object != null) {
                schemaObjects.computeIfAbsent(object.getObjectType(), k -> new ArrayList<>()).add(object);
            }
        }
    }

    /**
     * Retrieves an unmodifiable list of schema objects of a specific type.
     *
     * @param type the type of objects to retrieve.
     * @param <T>  the type of the schema object.
     * @return an unmodifiable list of objects of the specified type.
     */
    @SuppressWarnings("unchecked")
    public <T extends CatalogElement> List<T> getObjects(ObjectType type) {
        return (List<T>) Collections.unmodifiableList(schemaObjects.getOrDefault(type, Collections.emptyList()));
    }

    public List<Table> getTables() {
        return getObjects(ObjectType.TABLE);
    }

    public List<View> getViews() {
        return getObjects(ObjectType.VIEW);
    }
}

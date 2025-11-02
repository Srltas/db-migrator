package io.github.srltas.dbmigrator.app.config;

public record SourceConfig(String type, String url, String user, String password, java.util.List<String> schemas) {}

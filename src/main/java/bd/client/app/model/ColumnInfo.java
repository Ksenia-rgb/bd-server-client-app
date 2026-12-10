package bd.client.app.model;

public record ColumnInfo(String name, int jdbcType, String typeName, boolean autoIncrement, boolean generated) {}

package bd.client.app.dao;

import bd.client.app.exceptions.DataAccessException;
import bd.client.app.model.ColumnInfo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class MetadataDao {
    private static final Set<String> HIDDEN_TABLES = Set.of("app_users");

    public static List<String> getTableNames(Connection connection) {
        List<String> list = new ArrayList<>();
        try {
            String schema = connection.getSchema();
            try (ResultSet resultSet = connection.getMetaData().getTables(null, schema, "%", new String[]{"TABLE"})) {
                while (resultSet.next()) {
                    list.add(resultSet.getString("TABLE_NAME"));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Get table names fault", e);
        }
        return list.stream()
                .filter(t -> !HIDDEN_TABLES.contains(t.toLowerCase()))
                .toList();
    }

    public static List<ColumnInfo> getColumns(Connection connection, String tableName) {
        List<ColumnInfo> list = new ArrayList<>();
        try {
            String schema = connection.getSchema();
            try (ResultSet resultSet = connection.getMetaData().getColumns(null, schema, tableName, null)) {
                while (resultSet.next()) {
                    list.add(mapColumn(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Get columns from table " + tableName + " fault", e);
        }
        return list;
    }

    public static List<ColumnInfo> getPrimaryKeyColumns(Connection connection, String tableName) {
        List<String> pkByName = new ArrayList<>();
        try {
            String schema = connection.getSchema();
            try (ResultSet resultSet = connection.getMetaData().getPrimaryKeys(null, schema, tableName)) {
                while (resultSet.next()) {
                    String column = resultSet.getString("COLUMN_NAME");
                    pkByName.add(column);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Get primary keys columns from table " + tableName + " fault", e);
        }

        if (pkByName.isEmpty()) {
            return List.of();
        }

        Map<String, ColumnInfo> columnsByNames = getColumns(connection, tableName).stream()
                .collect(Collectors.toMap(ColumnInfo::name, c -> c));

        return pkByName.stream()
                .map(columnsByNames::get)
                .filter(Objects::nonNull)
                .toList();
    }

    public static int count(Connection connection, String tableName) {
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Get count rows from table " + tableName + " fault", e);
        }
    }

    private static ColumnInfo mapColumn(ResultSet resultSet) throws SQLException {
        String name = resultSet.getString("COLUMN_NAME");
        int jdbcType = resultSet.getInt("DATA_TYPE");
        String typeName = resultSet.getString("TYPE_NAME");
        boolean autoIncrement = resultSet.getString("IS_AUTOINCREMENT").equalsIgnoreCase("YES");
        boolean generated = resultSet.getString("IS_GENERATEDCOLUMN").equalsIgnoreCase("YES");
        return new ColumnInfo(name, jdbcType, typeName, autoIncrement, generated);
    }
}

package bd.client.app.dao;

import bd.client.app.exceptions.BusinessException;
import bd.client.app.exceptions.DataAccessException;
import bd.client.app.exceptions.ValidationException;
import bd.client.app.model.ColumnInfo;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TableDataDao {
    public static List<Map<String, Object>> findAll(Connection connection, String tableName, int offset, int limit) {
        String sql = "SELECT * FROM " + tableName + " ORDER BY id OFFSET ?";
        if (limit > 0) {
            sql = sql + " LIMIT ?";
        }

        List<Map<String, Object>> list = new ArrayList<>();
        try {
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setInt(1, offset);
            if (limit > 0) {
                statement.setInt(2, limit);
            }
            try (ResultSet res = statement.executeQuery()) {
                while (res.next()) {
                    list.add(map(res));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Connection with DB failed", e);
        }
        return list;
    }

    public static Map<String, Object> insert(Connection connection, String tableName, Map<String, Object> row) {
        List<ColumnInfo> insertColumns = MetadataDao.getColumns(connection, tableName).stream()
                .filter(c -> row.containsKey(c.name()))
                .filter(c -> !c.autoIncrement() && !c.generated())
                .toList();

        if (insertColumns.isEmpty()) {
            throw new ValidationException("There are no columns for insert in table " + tableName);
        }

        String columnList = insertColumns.stream()
                .map(ColumnInfo::name)
                .collect(Collectors.joining(", "));
        String placeholders = insertColumns.stream()
                .map(c -> "?")
                .collect(Collectors.joining(", "));

        String sql = "INSERT INTO " + tableName
                + "(" + columnList + ")" + "VALUES (" + placeholders + ") RETURNING *";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int i = 1;
            for (ColumnInfo columnInfo : insertColumns) {
                bind(statement, i++, row.get(columnInfo.name()), columnInfo);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return map(resultSet);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Insert in table " + tableName + " fault", e);
        }
    }

    public static Map<String, Object> update(Connection connection, String tableName,
                              Map<String, Object> pk, Map<String, Object> row) {
        List<ColumnInfo> pkColumns = MetadataDao.getPrimaryKeyColumns(connection, tableName);
        if (pkColumns.isEmpty()) {
            throw new BusinessException("Lookup primary keys failed for table " + tableName);
        }
        for (ColumnInfo columnInfo: pkColumns) {
            if (!row.containsKey(columnInfo.name()) || row.get(columnInfo.name()) == null) {
                throw new ValidationException("Primary key was not specified " + columnInfo.name());
            }
        }

        List<ColumnInfo> setColumns = MetadataDao.getColumns(connection, tableName).stream()
                .filter(c -> row.containsKey(c.name()))
                .filter(c -> pkColumns.stream()
                        .noneMatch(p -> p.name().equals(c.name())))
                .toList();
        if (setColumns.isEmpty()) {
            throw new ValidationException("There are no columns for update");
        }

        String setClause = setColumns.stream()
                .map(c -> c.name() + " = ?")
                .collect(Collectors.joining(", "));
        String where = pkColumns.stream()
                .map(c -> c.name() + " = ?")
                .collect(Collectors.joining());
        String sql = "UPDATE " + tableName
                + " SET " + setClause
                + " WHERE " + where
                + " RETURNING *";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int i = 1;
            for (ColumnInfo columnInfo : setColumns) {
                bind(statement, i++, row.get(columnInfo.name()), columnInfo);
            }
            for (ColumnInfo pkColumnInfo : pkColumns) {
                bind(statement, i++, pk.get(pkColumnInfo.name()), pkColumnInfo);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new BusinessException("Entry for update was not found");
                }
                return map(resultSet);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Update table failed", e);
        }
    }

    public static void delete(Connection connection, String tableName, Map<String, Object> row) {
        List<ColumnInfo> pkColumns = MetadataDao.getPrimaryKeyColumns(connection, tableName);
        if (pkColumns.isEmpty()) {
            throw new BusinessException("Lookup primary keys failed for table " + tableName);
        }
        for (ColumnInfo columnInfo: pkColumns) {
            if (!row.containsKey(columnInfo.name()) || row.get(columnInfo.name()) == null) {
                throw new ValidationException("Primary key was not specified " + columnInfo.name());
            }
        }

        String where = pkColumns.stream()
                .map(c -> c.name() + " = ?")
                .collect(Collectors.joining(" AND "));
        String sql = "DELETE FROM " + tableName + " WHERE " + where;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int i = 1;
            for (ColumnInfo columnInfo : pkColumns) {
                bind(statement, i++, row.get(columnInfo.name()), columnInfo);
            }
            int affected = statement.executeUpdate();
            if (affected == 0) {
                throw new BusinessException("Entry for delete was not found");
            }
        } catch (SQLException e) {
            throw new DataAccessException("Delete from DB failed", e);
        }
    }

    private static Map<String, Object> map(ResultSet resultSet) {
        try {
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            Map<String, Object> res = new LinkedHashMap<>();
            for (int i = 1; i <= columnCount; i++) {
                res.put(metaData.getColumnLabel(i), resultSet.getObject(i));
            }
            return res;
        } catch (SQLException e) {
            throw new IllegalStateException("ResultSet mapping failed", e);
        }
    }

    private static void bind(PreparedStatement statement, int index, Object value, ColumnInfo columnInfo) throws SQLException {
        if (value == null) {
            statement.setNull(index, columnInfo.jdbcType());
        } else {
            statement.setObject(index, value, columnInfo.jdbcType());
        }
    }
}

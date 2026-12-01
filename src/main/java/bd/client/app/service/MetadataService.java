package bd.client.app.service;

import bd.client.app.dao.MetadataDao;
import bd.client.app.dao.TableDataDao;
import bd.client.app.exceptions.DataAccessException;
import bd.client.app.infrastructure.ConnectionManager;
import bd.client.app.model.ColumnInfo;
import bd.client.app.model.Role;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MetadataService {
    private final Role role;

    private List<String> tableNamesCache;
    private Map<String, List<ColumnInfo>> columnsCache;

    public MetadataService(Role role) {
        this.role = role;
        this.tableNamesCache = new ArrayList<>();
        this.columnsCache = new HashMap<>();
    }

    public List<String> getTableNames() {
        if (tableNamesCache.isEmpty()) {
            try (Connection connection = getRoleConnection()) {
                tableNamesCache = MetadataDao.getTableNames(connection);
            } catch (SQLException e) {
                throw new DataAccessException("Connection with DB failed", e);
            }
        }
        return tableNamesCache;
    }

    public List<ColumnInfo> getColumns(String tableName) {
        validateTable(tableName);
        if (!columnsCache.containsKey(tableName)) {
            try (Connection connection = getRoleConnection()) {
                columnsCache.put(tableName, MetadataDao.getColumns(connection, tableName));
            } catch (SQLException e) {
                throw new DataAccessException("Get columns failed from table " + tableName, e);
            }
        }
        return columnsCache.get(tableName);
    }

    private void validateTable(String tableName) {
        try (Connection connection = getRoleConnection()) {
            if (!MetadataDao.getTableNames(connection).contains(tableName)) {
                throw new DataAccessException("Validate table failed for name " + tableName);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Connection with DB failed", e);
        }
    }

    public int count(String tableName) {
        validateTable(tableName);
        try (Connection connection = getRoleConnection()) {
            return MetadataDao.count(connection, tableName);
        } catch (SQLException e) {
            throw new DataAccessException("Connection with DB failed");
        }
    }

    private Connection getRoleConnection() {
        if (role == Role.User) {
            return ConnectionManager.getUserConnection();
        }
        return ConnectionManager.getAdminConnection();
    }
}

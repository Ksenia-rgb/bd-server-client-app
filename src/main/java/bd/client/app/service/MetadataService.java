package bd.client.app.service;

import bd.client.app.dao.MetadataDao;
import bd.client.app.exceptions.DataAccessException;
import bd.client.app.infrastructure.ConnectionManager;
import bd.client.app.model.ColumnInfo;
import bd.client.app.model.UserSession;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MetadataService {
    private final UserSession session;
    private final ConnectionManager connectionManager;

    private List<String> tableNamesCache;
    private Map<String, List<ColumnInfo>> columnsCache;

    public MetadataService(UserSession session) {
        this.session = session;
        this.connectionManager = session.connectionManager();
        this.tableNamesCache = new ArrayList<>();
        this.columnsCache = new HashMap<>();
    }

    public List<String> getTableNames() {
        if (tableNamesCache.isEmpty()) {
            try (Connection connection = connectionManager.getConnection()) {
                tableNamesCache = MetadataDao.getTableNames(connection);
            } catch (SQLException | RuntimeException e) {
                throw new DataAccessException("Connection with DB failed", e);
            }
        }
        return tableNamesCache;
    }

    public List<ColumnInfo> getColumns(String tableName) {
        validateTable(tableName);
        if (!columnsCache.containsKey(tableName)) {
            try (Connection connection = connectionManager.getConnection()) {
                columnsCache.put(tableName, MetadataDao.getColumns(connection, tableName));
            } catch (SQLException e) {
                throw new DataAccessException("Get columns failed from table " + tableName, e);
            } catch (RuntimeException e) {
                throw new DataAccessException("Connection with DB failed", e);
            }
        }
        return columnsCache.get(tableName);
    }

    public List<ColumnInfo> getPrimaryKeyColumns(String tableName) {
        validateTable(tableName);
        try (Connection connection = connectionManager.getConnection()) {
            return MetadataDao.getPrimaryKeyColumns(connection, tableName);
        } catch (SQLException e) {
            throw new DataAccessException("Get primary key columns failed from table " + tableName, e);
        } catch (RuntimeException e) {
            throw new DataAccessException("Connection with DB failed", e);
        }
    }

    public void validateTable(String tableName) {
        try (Connection connection = connectionManager.getConnection()) {
            if (!MetadataDao.getTableNames(connection).contains(tableName)) {
                throw new DataAccessException("Validate table failed for name " + tableName);
            }
        } catch (SQLException | RuntimeException e) {
            throw new DataAccessException("Connection with DB failed", e);
        }
    }

    public int count(String tableName) {
        validateTable(tableName);
        try (Connection connection = connectionManager.getConnection()) {
            return MetadataDao.count(connection, tableName);
        } catch (SQLException | RuntimeException e) {
            throw new DataAccessException("Connection with DB failed");
        }
    }
}

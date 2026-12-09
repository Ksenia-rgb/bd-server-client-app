package bd.client.app.service;

import bd.client.app.dao.TableDataDao;
import bd.client.app.exceptions.BusinessException;
import bd.client.app.exceptions.DataAccessException;
import bd.client.app.exceptions.ValidationException;
import bd.client.app.infrastructure.ConnectionManager;
import bd.client.app.model.Page;
import bd.client.app.model.Role;
import bd.client.app.model.UserSession;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class TableDataService {
    private final UserSession session;
    private final ConnectionManager connectionManager;
    private final MetadataService metadataService;

    public TableDataService(UserSession session, MetadataService metadataService) {
        this.session = session;
        this.connectionManager = session.connectionManager();
        this.metadataService = metadataService;
    }

    public Page<Map<String, Object>> getPage(String tableName, int page, int pageSize) {
        metadataService.validateTable(tableName);

        if (page < 1 || pageSize < 1) {
            throw new BusinessException("Incorrect page or page size");
        }

        int offset = (page - 1) * pageSize;
        try (Connection connection = connectionManager.getConnection()) {
            List<Map<String, Object>> list = TableDataDao.findAll(connection, tableName, offset, pageSize);
            return new Page<>(list, list.size());
        } catch (SQLException | RuntimeException e) {
            throw new DataAccessException("Connection with DB failed", e);
        }
    }

    public Map<String, Object> insert(String tableName, Map<String, Object> row) {
        requireAdmin();
        metadataService.validateTable(tableName);

        if (row == null || row.isEmpty()) {
            throw new ValidationException("No data for insert");
        }

        try (Connection connection = connectionManager.getConnection()) {
            return TableDataDao.insert(connection, tableName, row);
        } catch (SQLException | RuntimeException e) {
            throw new DataAccessException("Insert in table " + tableName + " fault", e);
        }
    }

    public Map<String, Object> update(String tableName, Map<String, Object> pk, Map<String, Object> changes) {
        requireAdmin();
        metadataService.validateTable(tableName);

        if (pk == null || pk.isEmpty() || changes == null || changes.isEmpty()) {
            throw new ValidationException("No data for update");
        }

        try (Connection connection = connectionManager.getConnection()) {
            return TableDataDao.update(connection, tableName, pk, changes);
        } catch (SQLException | RuntimeException e) {
            throw new DataAccessException("Update table table " + tableName + " fault", e);
        }
    }

    public void delete(String tableName, Map<String, Object> pk) {
        requireAdmin();
        metadataService.validateTable(tableName);

        if (pk == null || pk.isEmpty()) {
            throw new ValidationException("No data for delete");
        }

        try (Connection connection = connectionManager.getConnection()) {
            TableDataDao.delete(connection, tableName, pk);
        } catch (SQLException | RuntimeException e) {
            throw new DataAccessException("Delete from table " + tableName + " fault", e);
        }
    }

    public void deleteAll(String tableName, List<Map<String, Object>> rows) {
        requireAdmin();
        metadataService.validateTable(tableName);

        if (rows == null || rows.isEmpty()) {
            throw new ValidationException("No data for delete");
        }

        for (Map<String, Object> pk : rows) {
            if (pk == null || pk.isEmpty()) {
                throw new ValidationException("No data for delete");
            }
        }

        try (Connection connection = connectionManager.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                for (Map<String, Object> pk : rows) {
                    TableDataDao.delete(connection, tableName, pk);
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        } catch (SQLException | RuntimeException e) {
            throw new DataAccessException("Delete from table " + tableName + " fault", e);
        }
    }

    private void requireAdmin() {
        if (session.role() != Role.Admin) {
            throw new BusinessException("No permissions to change data");
        }
    }
}

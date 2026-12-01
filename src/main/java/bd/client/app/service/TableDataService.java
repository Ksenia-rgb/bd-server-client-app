package bd.client.app.service;

import bd.client.app.dao.MetadataDao;
import bd.client.app.dao.TableDataDao;
import bd.client.app.exceptions.BusinessException;
import bd.client.app.exceptions.DataAccessException;
import bd.client.app.infrastructure.ConnectionManager;
import bd.client.app.model.Page;
import bd.client.app.model.Role;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class TableDataService {
    private final Role role;

    public TableDataService(Role role) {
        this.role = role;
    }

    public Page<Map<String, Object>> getPage(String tableName, int page, int pageSize) {
        validateTable(tableName);

        if (page < 1 || pageSize < 1) {
            throw new BusinessException("Incorrect page or page size");
        }
        int offset = (page - 1) * pageSize;
        try (Connection connection = getRoleConnection()) {
            List<Map<String, Object>> list = TableDataDao.findAll(connection, tableName, offset, pageSize);
            return new Page<>(list, list.size());
        } catch (SQLException e) {
            throw new DataAccessException("Connection with DB failed", e);
        }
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

    private Connection getRoleConnection() {
        if (role == Role.User) {
            return ConnectionManager.getUserConnection();
        }
        return ConnectionManager.getAdminConnection();
    }
}

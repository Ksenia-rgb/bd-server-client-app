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
    private final ConnectionManager connectionManager;
    private final MetadataService metadataService;

    public TableDataService(ConnectionManager cm, MetadataService service) {
        this.connectionManager = cm;
        this.metadataService = service;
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
        } catch (SQLException e) {
            throw new DataAccessException("Connection with DB failed", e);
        }
    }
}

package bd.client.app.service;

import bd.client.app.dao.TableDataDao;
import bd.client.app.exceptions.DataAccessException;
import bd.client.app.exceptions.ValidationException;
import bd.client.app.export.XlsxExporter;
import bd.client.app.export.TableExporter;
import bd.client.app.infrastructure.ConnectionManager;
import bd.client.app.model.ColumnInfo;
import bd.client.app.model.ExportData;
import bd.client.app.model.TableExportData;
import bd.client.app.model.UserSession;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportService {
    private final Map<String, TableExporter> exporters;
    private final ConnectionManager connectionManager;
    private final MetadataService metadataService;

    public ReportService(UserSession session, MetadataService metadataService) {
        this.exporters = new LinkedHashMap<>();
        this.exporters.put("xlsx", new XlsxExporter());

        this.connectionManager = session.connectionManager();
        this.metadataService = metadataService;
    }

    public void exportTable(ExportData exportData, Path file) {
        if (exportData.tableNames() == null || exportData.tableNames().isEmpty()) {
            throw new ValidationException("Select table for export");
        }
        if (exporters.get(exportData.format()) == null) {
            throw new ValidationException("Incorrect format");
        }

        List<TableExportData> data = new ArrayList<>();
        try (Connection connection = connectionManager.getConnection()) {
            for (String tableName : exportData.tableNames().stream().map(this::formatNameReverse).toList()) {
                List<ColumnInfo> columns = metadataService.getColumns(tableName);
                List<Map<String, Object>> rows = TableDataDao.findAll(connection, tableName, 0, -1);
                data.add(new TableExportData(tableName, columns, rows));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Connection with DB failed");
        }

        try {
            exporters.get(exportData.format()).export(data, file);
        } catch (IOException e) {
            throw new DataAccessException("Write file failed");
        }
    }

    public List<String> getFormatNames() {
        return exporters.keySet().stream().toList();
    }

    private String formatNameReverse(String tableName) {
        return tableName.substring(0, 1).toLowerCase() + tableName.substring(1);
    }
}

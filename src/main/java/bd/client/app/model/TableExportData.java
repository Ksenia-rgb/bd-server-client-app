package bd.client.app.model;

import java.util.List;
import java.util.Map;

public record TableExportData(String tableName, List<ColumnInfo> columns, List<Map<String, Object>> rows) {}
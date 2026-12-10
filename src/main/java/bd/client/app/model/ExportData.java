package bd.client.app.model;

import java.util.List;

public record ExportData(String format, List<String> tableNames) {}

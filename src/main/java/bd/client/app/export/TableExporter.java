package bd.client.app.export;

import bd.client.app.model.ColumnInfo;
import bd.client.app.model.TableExportData;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public interface TableExporter {
    void export(List<TableExportData> tables, Path file) throws IOException;
    String extension();
}

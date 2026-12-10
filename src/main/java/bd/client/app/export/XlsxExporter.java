package bd.client.app.export;

import bd.client.app.exceptions.ValidationException;
import bd.client.app.model.ColumnInfo;
import bd.client.app.model.TableExportData;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class XlsxExporter implements TableExporter {
    @Override
    public String extension() {
        return "xlsx";
    }

    @Override
    public void export(List<TableExportData> tables, Path file) throws IOException {
        if (tables == null || tables.isEmpty()) {
            throw new ValidationException("There are no data for export");
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dateStyle   = createDateStyle(workbook, "yyyy-mm-dd");
            CellStyle dateTimeStyle = createDateStyle(workbook, "yyyy-mm-dd hh:mm:ss");

            for (TableExportData table : tables) {
                Sheet sheet = workbook.createSheet(uniqueSheetName(workbook, table.tableName()));
                writeSheet(sheet, table, headerStyle, dateStyle, dateTimeStyle);
            }

            try (OutputStream out = Files.newOutputStream(file)) {
                workbook.write(out);
            }
        }
    }

    private void writeSheet(Sheet sheet, TableExportData table, CellStyle headerStyle, CellStyle dateStyle, CellStyle dateTimeStyle) {
        List<ColumnInfo> columns = table.columns();
        List<Map<String, Object>> rows = table.rows();

        Row header = sheet.createRow(0);
        for (int i = 0; i < columns.size(); i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(formatField(columns.get(i).name()));
            cell.setCellStyle(headerStyle);
        }

        for (int r = 0; r < rows.size(); r++) {
            Row row = sheet.createRow(r + 1);
            Map<String, Object> data = rows.get(r);

            for (int c = 0; c < columns.size(); c++) {
                Cell cell = row.createCell(c);
                writeCell(cell, data.get(columns.get(c).name()), dateStyle, dateTimeStyle);
            }
        }

        for (int i = 0; i < columns.size(); i++) {
            int width = computeColumnWidth(columns.get(i).name(), rows, columns.get(i).name());
            sheet.setColumnWidth(i, Math.min(60 * 256, Math.max(12 * 256, width)));
        }

        sheet.createFreezePane(0, 1);
        if (!rows.isEmpty()) {
            sheet.setAutoFilter(new CellRangeAddress(0, rows.size(), 0, columns.size() - 1));
        }
    }

    private static void writeCell(Cell cell, Object value, CellStyle dateStyle, CellStyle dateTimeStyle) {
        if (value == null) {
            cell.setBlank();
            return;
        }
        if (value instanceof Number n) {
            cell.setCellValue(n.doubleValue());
        } else if (value instanceof Boolean b) {
            cell.setCellValue(b);
        } else if (value instanceof LocalDate d) {
            cell.setCellValue(d);
            cell.setCellStyle(dateStyle);
        } else if (value instanceof LocalDateTime dt) {
            cell.setCellValue(dt);
            cell.setCellStyle(dateTimeStyle);
        } else if (value instanceof java.sql.Date d) {
            cell.setCellValue(d.toLocalDate());
            cell.setCellStyle(dateStyle);
        } else if (value instanceof java.sql.Timestamp ts) {
            cell.setCellValue(ts.toLocalDateTime());
            cell.setCellStyle(dateTimeStyle);
        } else {
            cell.setCellValue(String.valueOf(value));
        }
    }

    private static CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        return style;
    }

    private static CellStyle createDateStyle(Workbook workbook, String format) {
        CellStyle s = workbook.createCellStyle();
        CreationHelper ch = workbook.getCreationHelper();
        s.setDataFormat(ch.createDataFormat().getFormat(format));
        return s;
    }

    private static int computeColumnWidth(String name, List<Map<String, Object>> rows, String field) {
        int maxLen = name.length();
        for (Map<String, Object> row : rows) {
            Object v = row.get(field);
            if (v != null) {
                int len = String.valueOf(v).length();
                if (len > maxLen) {
                    maxLen = len;
                }
            }
        }
        return (maxLen + 2) * 256;
    }

    private static String sanitizeSheetName(String name) {
        String s = name == null ? "" : name.replaceAll("[:\\\\/?*\\[\\]]", "_");
        if (s.isBlank()) {
            s = "Table";
        }
        if (s.length() > 31) {
            s = s.substring(0, 31);
        }
        return s;
    }

    private static String uniqueSheetName(Workbook workbook, String desired) {
        String base = sanitizeSheetName(desired);
        String name = desired;
        int suffix = 1;
        while (workbook.getSheet(name) != null) {
            String suffixStr = "_" + suffix;
            int maxBase = 31 - suffixStr.length();
            name = (base.length() > maxBase ? base.substring(0, maxBase) : base) + suffixStr;
            suffix++;
        }
        return name;
    }

    private static String formatName(String tableName) {
        return tableName.substring(0, 1).toUpperCase() + tableName.substring(1);
    }

    private static String formatField(String field) {
        return formatName(field).replace('_', ' ');
    }
}

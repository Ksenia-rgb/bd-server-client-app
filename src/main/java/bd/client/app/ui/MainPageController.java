package bd.client.app.ui;

import bd.client.app.model.*;
import bd.client.app.service.MetadataService;
import bd.client.app.service.TableDataService;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.Map;

public class MainPageController {
    @FXML private TableView<Map<String, Object>> tableView;

    @FXML private ToggleButton btnDiagnosis;
    @FXML private ToggleButton btnWards;
    @FXML private ToggleButton btnPeople;

    @FXML private Button btnAdd;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private Button btnExport;
    @FXML private Button btnRefresh;

    @FXML private Button btnPrevPage;
    @FXML private Label lblPageInfo;
    @FXML private Button btnNextPage;

    private String currentTable;
    private List<ColumnInfo> currentColumns;

    private final Role role;
    private int page;
    private int totalPages;
    private static final int pageSize = 10;

    private final MetadataService metadataService;
    private final TableDataService tableDataService;

    public MainPageController() {
        this.role = Role.User;
        this.page = 0;
        this.totalPages = 0;
        this.metadataService = new MetadataService(role);
        this.tableDataService = new TableDataService(role);
    }

    public void onBtnDiagnosis() {
        final String table = "diagnosis";
        page = 1;
        totalPages = getTableTotalPages(table);

        loadPage(table);
    }

    public void onBtnWards() {
        final String table = "wards";
        page = 1;
        totalPages = getTableTotalPages(table);

        loadPage(table);
    }

    public void onBtnPeople() {
        final String table = "people";
        page = 1;
        totalPages = getTableTotalPages(table);

        loadPage(table);
    }

    public void onBtnPrevPage() {
        if (currentTable == null || page <= 1) {
            return;
        }
        page--;
        loadPage(currentTable);
    }

    public void onBtnNextPage() {
        if (currentTable == null || page >= totalPages) {
            return;
        }
        page++;
        loadPage(currentTable);
    }

    private void loadPage(String tableName) {
        if (!tableName.equals(currentTable)) {
            currentTable = tableName;
            currentColumns = metadataService.getColumns(tableName);
            rebuildColumns(currentColumns);
        }
        updatePaginationControls();
        tableView.getItems().setAll(tableDataService.getPage(tableName, page, pageSize).items());
    }

    private void rebuildColumns(List<ColumnInfo> columns) {
        tableView.getColumns().clear();

        for (ColumnInfo columnInfo: columns) {
            TableColumn<Map<String, Object>, String> tableColumn = new TableColumn<>(columnInfo.name());
            tableColumn.setCellValueFactory(cd -> {
                Object value = cd.getValue().get(columnInfo.name());
                return new SimpleStringProperty(value == null ? "" : value.toString());
            });

            tableView.getColumns().add(tableColumn);
        }
    }

    private void updatePaginationControls() {
        btnPrevPage.setDisable(page <= 1);
        btnNextPage.setDisable(page >= totalPages);
        lblPageInfo.setText(page + " / " + totalPages);
    }

    private int getTableTotalPages(String tableName) {
        return (metadataService.count(tableName) + pageSize - 1) / pageSize;
    }

    private void alertWindow(final String header, final String content, final String title) {
        final Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

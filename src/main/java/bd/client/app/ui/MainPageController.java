package bd.client.app.ui;

import bd.client.app.model.*;
import bd.client.app.service.MetadataService;
import bd.client.app.service.TableDataService;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Map;

public class MainPageController {
    @FXML private TableView<Map<String, Object>> tableView;

    @FXML private VBox tablesSwitcher;
    private ToggleGroup tablesBtnGroup;

    @FXML private Button btnAdd;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private Button btnRefresh;
    @FXML private MenuButton btnMore;

    @FXML private Button btnPrevPage;
    @FXML private Button btnNextPage;
    @FXML private Label lblPageCurrent;
    @FXML private Label lblPageCount;

    @FXML private Label lblUser;
    @FXML private Label lblRole;
    @FXML private Label lblTableName;
    @FXML private Label lblRowsCount;

    private String currentTable = "";
    private int currentCountRows = 0;
    private List<ColumnInfo> currentColumns;

    private int currentPage = 0;
    private int currentTotalPages = 0;
    private static final int pageSize = 16;

    private final MetadataService metadataService;
    private final TableDataService tableDataService;
    private final UserSession userSession;

    public MainPageController(MetadataService metadataService, TableDataService tableDataService, UserSession session) {
        this.userSession = session;
        this.metadataService = metadataService;
        this.tableDataService = tableDataService;
    }

    @FXML
    public void initialize() {
        if (userSession.role() == Role.User) {
            disableAdminButtons();
        }

        tablesBtnGroup = new ToggleGroup();
        List<String> tableNames = metadataService.getTableNames();

        for (String tableName : tableNames) {
            ToggleButton btn = new ToggleButton(formatTableName(tableName));
            btn.setToggleGroup(tablesBtnGroup);
            btn.setMaxWidth(Double.MAX_VALUE);
            VBox.setVgrow(btn, Priority.ALWAYS);
            btn.setOnAction(e -> switchTable(tableName));
            tablesSwitcher.getChildren().add(btn);
        }

        tablesBtnGroup.selectedToggleProperty().addListener((obs, oldT, newT) -> {
            if (newT == null) {
                tablesBtnGroup.selectToggle(oldT);
            }
        });

        lblRole.setText(userSession.role().name());
        lblUser.setText(userSession.appUser().login());
    }

    public void onBtnPrevPage() {
        if (currentTable == null || currentPage <= 1) {
            return;
        }
        loadPage(currentTable, currentPage - 1);
    }

    public void onBtnNextPage() {
        if (currentTable == null || currentPage >= currentTotalPages) {
            return;
        }
        loadPage(currentTable, currentPage + 1);
    }

    private void switchTable(String tableName) {
        loadPage(tableName, 1);
    }

    private void loadPage(String tableName, int page) {
        if (!tableName.equals(currentTable)) {
            currentTable = tableName;
            currentCountRows = metadataService.count(tableName);
            currentColumns = metadataService.getColumns(tableName);
            currentTotalPages = getTableTotalPages(tableName);

            updateTableControls();
            rebuildColumns(currentColumns);
        }
        currentPage = page;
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

    private void updateTableControls() {
        lblTableName.setText(formatTableName(currentTable));
        lblRowsCount.setText(Integer.toString(currentCountRows));
    }

    private void updatePaginationControls() {
        btnPrevPage.setDisable(currentPage <= 1);
        btnNextPage.setDisable(currentPage >= currentTotalPages);
        lblPageCurrent.setText(Integer.toString(currentPage));
        lblPageCount.setText(Integer.toString(currentTotalPages));
    }

    private int getTableTotalPages(String tableName) {
        return (metadataService.count(tableName) + pageSize - 1) / pageSize;
    }

    private void disableAdminButtons() {
        btnAdd.setDisable(true);
        btnUpdate.setDisable(true);
        btnDelete.setDisable(true);
        btnRefresh.setDisable(true);
        btnMore.setDisable(true);
    }

    private String formatTableName(String tableName) {
        return tableName.substring(0, 1).toUpperCase() + tableName.substring(1);
    }

    private void alertWindow(final String header, final String content, final String title) {
        final Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

package bd.client.app.ui;

import bd.client.app.exceptions.BusinessException;
import bd.client.app.exceptions.DataAccessException;
import bd.client.app.exceptions.ValidationException;
import bd.client.app.model.*;
import bd.client.app.service.*;
import bd.client.app.ui.addedit.AddEditDialogFactory;
import bd.client.app.ui.alert.AlertDialogController;
import bd.client.app.ui.alert.AlertDialogFactory;
import bd.client.app.ui.export.ExportDialogFactory;
import bd.client.app.ui.patient.PatientDialogFactory;
import bd.client.app.ui.user.UserDialogFactory;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class MainPageController {
    @FXML private TableView<Map<String, Object>> tableView;

    @FXML private VBox tablesSwitcher;
    private ToggleGroup tablesBtnGroup;

    @FXML private Button btnAdd;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private Button btnRefresh;
    @FXML private MenuButton btnMore;
    @FXML private MenuItem miCreateUser;

    @FXML private Button btnPrevPage;
    @FXML private Button btnNextPage;
    @FXML private Label lblPageCurrent;
    @FXML private Label lblPageCount;

    @FXML private Label lblUser;
    @FXML private Label lblRole;
    @FXML private Label lblTableName;
    @FXML private Label lblRowsCount;

    private String currentTable;
    private List<ColumnInfo> currentColumns;

    private int currentPage;
    private int currentTotalPages;
    private static final int pageSize = 12;

    private final UserSession userSession;
    private final MetadataService metadataService;
    private final TableDataService tableDataService;
    private final DiagnosisService diagnosisService;
    private final WardService wardService;
    private final ReportService reportService;
    private final UserService userService;

    private static final Logger log = LoggerFactory.getLogger(MainPageController.class);

    public MainPageController(UserSession session, MetadataService ms, TableDataService ts,
                              DiagnosisService ds, WardService ws, ReportService rs, UserService us) {
        this.userSession = session;
        this.metadataService = ms;
        this.tableDataService = ts;
        this.wardService = ws;
        this.diagnosisService = ds;
        this.reportService = rs;
        this.userService = us;
    }

    @FXML
    public void initialize() {
        try {
            disableAdminButtons(false);
            if (!userSession.role().isAdmin()) {
                miCreateUser.setDisable(true);
            }

            lblRole.setText(userSession.role().name());
            lblUser.setText(userSession.appUser().login());

            tableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

            tablesBtnGroup = new ToggleGroup();
            List<String> tableNames = metadataService.getTableNames();
            for (String tableName : tableNames) {
                ToggleButton btn = new ToggleButton(formatName(tableName));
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

            btnAdd.disableProperty().bind(
                    Bindings.isEmpty(tableView.getColumns())
                            .or(new SimpleBooleanProperty(!userSession.role().isAdmin())));
            btnUpdate.disableProperty().bind(
                    Bindings.size(tableView.getSelectionModel().getSelectedItems())
                            .isNotEqualTo(1)
                            .or(new SimpleBooleanProperty(!userSession.role().isAdmin())));
            btnDelete.disableProperty().bind(
                    Bindings.isEmpty(tableView.getSelectionModel().getSelectedItems())
                            .or(new SimpleBooleanProperty(!userSession.role().isAdmin())));
            btnRefresh.disableProperty().bind(
                    Bindings.isEmpty(tableView.getColumns()));
        } catch (Exception e) {
            log.error("Initialize main page fault, e");
            tableView.setPlaceholder(new Label("Data load fault: " + e.getMessage()));
        }
    }

    @FXML
    public void onBtnPrevPage() {
        if (currentTable == null || currentPage <= 1) {
            return;
        }
        handleAction(() -> loadPage(currentTable, currentPage - 1));
    }

    @FXML
    public void onBtnNextPage() {
        if (currentTable == null || currentPage >= currentTotalPages) {
            return;
        }
        handleAction(() -> loadPage(currentTable, currentPage + 1));
    }

    @FXML
    public void onBtnAdd() {
        if (currentTable.isBlank()) {
            return;
        }
        handleAction(() -> {
            Map<String, Object> row;
            if (Objects.equals(currentTable, "people")) {
                row = PatientDialogFactory.show(diagnosisService, wardService, null, false);
            } else {
                row = AddEditDialogFactory.show(metadataService, currentTable, null, false);
            }
            if (row == null) {
                return;
            }
            tableDataService.insert(currentTable, row);
            loadPage(currentTable, currentPage);
        });
    }

    @FXML
    public void onBtnUpdate() {
        Map<String, Object> selected = tableView.getSelectionModel().getSelectedItem();
        if (currentTable.isBlank() || selected == null) {
            return;
        }
        handleAction(() -> {
            Map<String, Object> changes;
            if (Objects.equals(currentTable, "people")) {
                changes = PatientDialogFactory.show(diagnosisService, wardService, selected, true);
            } else {
                changes = AddEditDialogFactory.show(metadataService, currentTable, selected, true);
            }
            if (changes == null) {
                return;
            }
            Map<String, Object> pk = primaryKeyFrom(currentTable, selected);
            tableDataService.update(currentTable, pk, changes);
            loadPage(currentTable, currentPage);
        });
    }

    @FXML
    public void onBtnDelete() {
        List<Map<String, Object>> selected = tableView.getSelectionModel().getSelectedItems();
        if (currentTable.isBlank() || selected == null || selected.isEmpty()) {
            return;
        }
        handleAction(() -> {
            if (!AlertDialogFactory.confirm(window(), "Delete", "Delete " + selected.size() + " rows?")) {
                return;
            }
            tableDataService.deleteAll(currentTable, selected);
            loadPage(currentTable, currentPage);
        });
    }

    @FXML
    public void onBtnRefresh() {
        if (currentTable == null || currentTable.isBlank()) {
            return;
        }
        handleAction(() -> loadPage(currentTable, currentPage));
    }

    @FXML
    public void onBtnExport() {
        handleAction(() -> {
            ExportData exportData = ExportDialogFactory.show(metadataService, reportService);
            if (exportData == null) {
                return;
            }

            FileChooser fc = new FileChooser();
            fc.setTitle("Export");
            fc.setInitialFileName("report-" + LocalDate.now() + "." + exportData.format());
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Format files", "*." + exportData.format()));

            File file = fc.showSaveDialog(window());
            if (file == null) {
                return;
            }
            reportService.exportTable(exportData, file.toPath());
        });
    }

    @FXML
    public void onBtnDiagram() {
        handleAction(() -> WardOccupancyDialog.show(wardService, window()));
    }

    @FXML
    public void onBtnCreateUser() {
        handleAction(() -> UserDialogFactory.show(userService, window()));
    }

    private void switchTable(String tableName) {
        handleAction(() -> loadPage(tableName, 1));
    }

    private void loadPage(String tableName, int page) {
        if (!tableName.equals(currentTable)) {
            currentTable = tableName;
            currentColumns = metadataService.getColumns(tableName);
            rebuildColumns(currentColumns);
        }
        currentPage = page;
        currentTotalPages = getTableTotalPages(tableName);
        updatePaginationControls();
        updateTableControls();
        tableView.getItems().setAll(tableDataService.getPage(tableName, page, pageSize).items());
    }

    private void rebuildColumns(List<ColumnInfo> columns) {
        tableView.getColumns().clear();

        for (ColumnInfo columnInfo: columns) {
            TableColumn<Map<String, Object>, String> tableColumn = new TableColumn<>(formatField(columnInfo.name()));
            tableColumn.setCellValueFactory(cd -> {
                Object value = cd.getValue().get(columnInfo.name());
                return new SimpleStringProperty(value == null ? "" : value.toString());
            });

            tableView.getColumns().add(tableColumn);
        }
    }

    private Map<String, Object> primaryKeyFrom(String tableName, Map<String, Object> row) {
        List<ColumnInfo> pkCols = metadataService.getPrimaryKeyColumns(tableName);
        Map<String, Object> pk = new LinkedHashMap<>();
        for (ColumnInfo columnInfo : pkCols) {
            pk.put(columnInfo.name(), row.get(columnInfo.name()));
        }
        return pk;
    }

    private void updateTableControls() {
        lblTableName.setText(formatName(currentTable));
        lblRowsCount.setText(Integer.toString(metadataService.count(currentTable)));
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

    private void disableAdminButtons(boolean checkRole) {
        if (!checkRole || (checkRole && !userSession.role().isAdmin())) {
            btnAdd.setDisable(true);
            btnUpdate.setDisable(true);
            btnDelete.setDisable(true);
            btnRefresh.setDisable(true);
        }
    }

    private String formatName(String tableName) {
        return tableName.substring(0, 1).toUpperCase() + tableName.substring(1);
    }

    private String formatField(String field) {
        return formatName(field).replace('_', ' ');
    }

    private void handleAction(Runnable action) {
        try {
            action.run();
        } catch (ValidationException | BusinessException e) {
            AlertDialogFactory.show(window(), AlertDialogController.Kind.WARNING,
                    "Check data", e.getMessage());
        } catch (DataAccessException e) {
            log.error("Data access fault", e);
            AlertDialogFactory.show(window(), AlertDialogController.Kind.ERROR,
                    "Error", "The operation could not be completed.\nPlease, try again later.");
        } catch (Exception e) {
            log.error("Unexpected error", e);
            AlertDialogFactory.show(window(), AlertDialogController.Kind.ERROR,
                    "Error", "An unexpected error has occurred.\nPlease, contact the administrator.");
        }
    }

    private Window window() {
        return tableView.getScene().getWindow();
    }
}

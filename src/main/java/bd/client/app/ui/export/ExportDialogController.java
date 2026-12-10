package bd.client.app.ui.export;

import bd.client.app.exceptions.ValidationException;
import bd.client.app.model.ExportData;
import bd.client.app.service.MetadataService;
import bd.client.app.service.ReportService;
import bd.client.app.ui.alert.AlertDialogController;
import bd.client.app.ui.alert.AlertDialogFactory;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxListCell;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExportDialogController {
    @FXML private ListView<String> lvTable;
    @FXML private ComboBox<String> cbFormat;

    private Dialog<ExportData> dialog;
    private DialogPane pane;
    private Map<String, BooleanProperty> selectedMap;

    public void init(MetadataService metadataService, ReportService reportService, Dialog<ExportData> dialog) {
        this.dialog = dialog;
        this.pane = dialog.getDialogPane();

        List<String> tableNames = metadataService.getTableNames().stream()
                .map(this::formatName)
                .toList();
        List<String> formatNames = reportService.getFormatNames();

        selectedMap = new LinkedHashMap<>();
        for (String tableName : tableNames) {
            selectedMap.put(tableName, new SimpleBooleanProperty(true));
        }

        ObservableList<String> items = FXCollections.observableArrayList(tableNames);
        lvTable.setItems(items);
        lvTable.setCellFactory(CheckBoxListCell.forListView(selectedMap::get));
        lvTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        ObservableList<String> formats = FXCollections.observableArrayList(formatNames);
        cbFormat.setItems(formats);

        wireButtons();
    }

    private void wireButtons() {
        ButtonType saveType = new ButtonType("Load", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

        pane.getButtonTypes().setAll(saveType, cancelType);

        Button btnSave = (Button)pane.lookupButton(saveType);
        btnSave.getStyleClass().add("primary");

        Button btnCancel = (Button)pane.lookupButton(cancelType);
        btnCancel.getStyleClass().add("secondary");

        btnSave.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                collect();
            } catch (ValidationException e) {
                AlertDialogFactory.show(pane.getScene().getWindow(), AlertDialogController.Kind.WARNING, "Check data", e.getMessage());
                event.consume();
            }
        });

        dialog.setResultConverter(btn -> btn == saveType ? collect() : null);
    }

    private ExportData collect() {
        List<String> tableNames = selectedMap.entrySet().stream()
                .filter(e -> e.getValue().get())
                .map(Map.Entry::getKey)
                .toList();
        if (tableNames.isEmpty()) {
            throw new ValidationException("Select \"Tables\"");
        }

        String format = cbFormat.getValue();
        if (format == null || format.isBlank()) {
            throw new ValidationException("Select \"Format\"");
        }
        return new ExportData(format, tableNames);
    }

    private String formatName(String tableName) {
        return tableName.substring(0, 1).toUpperCase() + tableName.substring(1);
    }
}

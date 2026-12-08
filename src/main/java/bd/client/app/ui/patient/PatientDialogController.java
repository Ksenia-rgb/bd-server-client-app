package bd.client.app.ui.patient;

import bd.client.app.exceptions.ValidationException;
import bd.client.app.model.Diagnosis;
import bd.client.app.model.Ward;
import bd.client.app.service.DiagnosisService;
import bd.client.app.service.WardService;
import bd.client.app.ui.alert.AlertDialogController;
import bd.client.app.ui.alert.AlertDialogFactory;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PatientDialogController {
    @FXML private Label lblHeader, lblSubtitle, lblWardHint, lblNoWards;
    @FXML private TextField txtLastName, txtFirstName, txtFatherName;
    @FXML private ComboBox<Diagnosis> cbDiagnosis;
    @FXML private TableView<Ward> tblWards;
    @FXML private TableColumn<Ward, String> colWardName;
    @FXML private TableColumn<Ward, Number> colWardFree, colWardTotal;

    private DiagnosisService diagnosisService;
    private WardService wardService;
    private Integer currentWardId;
    private Integer currentPatientId;
    private Dialog<Map<String, Object>> dialog;
    private DialogPane pane;

    public void init(DiagnosisService ds, WardService ws, Dialog<Map<String, Object>> dialog,
                     Map<String, Object> initial, boolean isEdit) {
        this.diagnosisService = ds;
        this.wardService = ws;
        this.dialog = dialog;
        this.pane = dialog.getDialogPane();

        lblHeader.setText((isEdit ? "Update: " : "Insert: ") + "People");
        lblSubtitle.setText("Enter new values for row");

        setupTable();
        loadDiagnoses();
        wireCascade();
        wireButtons();
        if (initial != null) {
            fillFrom(initial);
        }
    }

    private void setupTable() {
        colWardName.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().name()));
        colWardFree.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().freePlaces()));
        colWardTotal.setCellValueFactory(cd -> new SimpleIntegerProperty(cd.getValue().maxCount()));
    }

    private void loadDiagnoses() {
        cbDiagnosis.getItems().setAll(diagnosisService.findAll());
        cbDiagnosis.setConverter(new StringConverter<>() {
            @Override public String toString(Diagnosis d) { return d == null ? "" : d.name(); }
            @Override public Diagnosis fromString(String s) { return null; }
        });
    }

    private void wireCascade() {
        cbDiagnosis.valueProperty().addListener((obs, oldD, newD) -> {
            if (newD == null) {
                tblWards.setVisible(false);
                tblWards.setManaged(false);
                lblWardHint.setVisible(true);
                lblWardHint.setText("Select diagnosis");
                return;
            }
            reloadWards(newD);
        });
    }

    private void reloadWards(Diagnosis diagnosis) {
        List<Ward> available = wardService.getAvailableWards(diagnosis.id(),
                currentWardId == null ? -1 : currentWardId, currentPatientId == null ? -1 : currentPatientId);

        tblWards.getItems().setAll(available);

        if (available.isEmpty()) {
            tblWards.getSelectionModel().clearSelection();
            tblWards.setVisible(false);
            tblWards.setManaged(false);
            lblWardHint.setVisible(false);
            lblNoWards.setVisible(true);
            lblNoWards.setManaged(true);
            lblNoWards.setText("There is no wards for patient with diagnosis \"" + diagnosis.name() + "\"");
            return;
        }
        tblWards.setVisible(true);
        tblWards.setManaged(true);
        lblNoWards.setVisible(false);
        lblNoWards.setManaged(false);
        lblWardHint.setVisible(false);
        if (currentWardId != null) {
            Ward current = available.stream()
                    .filter(w -> w.id() == currentPatientId)
                    .findFirst()
                    .orElse(null);
            if (current != null) {
                tblWards.getSelectionModel().select(current);
                tblWards.scrollTo(current);
                return;
            }
        }
        tblWards.getSelectionModel().selectFirst();
    }

    private void wireButtons() {
        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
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

    private Map<String, Object> collect() {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("first_name", txtFirstName.getText().trim());
        row.put("last_name", txtLastName.getText().trim());
        row.put("father_name", txtFatherName.getText().trim());

        String txt = txtFirstName.getText();
        if (txt == null || txt.isBlank()) {
            throw new ValidationException("Select \"First name\"");
        }
        row.put("first_name", txt.trim());

        txt = txtLastName.getText();
        if (txt == null || txt.isBlank()) {
            throw new ValidationException("Select \"Last name\"");
        }
        row.put("last_name", txt.trim());

        txt = txtFatherName.getText();
        if (txt == null || txt.isBlank()) {
            throw new ValidationException("Select \"Father name\"");
        }
        row.put("father_name", txt.trim());

        Diagnosis d = cbDiagnosis.getValue();
        if (d == null) {
            throw new ValidationException("Select \"Diagnosis\"");
        }
        row.put("diagnosis_id", d.id());

        Ward w = tblWards.getSelectionModel().getSelectedItem();
        if (w == null) {
            throw new ValidationException("Select \"Ward\"");
        }
        row.put("ward_id", w.id());

        return row;
    }

    private void fillFrom(Map<String, Object> initial) {
        txtLastName.setText(String.valueOf(initial.getOrDefault("last_name", "")));
        txtFirstName.setText(String.valueOf(initial.getOrDefault("first_name", "")));
        txtFatherName.setText(String.valueOf(initial.getOrDefault("father_name", "")));

        if (initial.get("id") instanceof Number n) {
            currentPatientId = n.intValue();
        }

        if (initial.get("ward_id") instanceof Number n) {
            currentWardId = n.intValue();
        }

        if (initial.get("diagnosis_id") instanceof Number n) {
            cbDiagnosis.getItems().stream()
                    .filter(d -> d.id() == n.intValue())
                    .findFirst()
                    .ifPresent(cbDiagnosis::setValue);
        }
    }
}
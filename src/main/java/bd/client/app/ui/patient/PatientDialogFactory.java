package bd.client.app.ui.patient;

import bd.client.app.MainApplication;
import bd.client.app.service.DiagnosisService;
import bd.client.app.service.WardService;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;

import java.io.IOException;
import java.net.URL;
import java.util.Map;

public class PatientDialogFactory {
    private PatientDialogFactory(){}

    public static Map<String, Object> show(DiagnosisService diagnosisService, WardService wardService,
                                           Map<String, Object> initial, boolean isEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(PatientDialogFactory.class.getResource("/bd/client/app/patient-dialog.fxml"));
            Parent content = loader.load();
            PatientDialogController controller = loader.getController();

            Dialog<Map<String, Object>> dialog = new Dialog<>();
            dialog.setTitle((isEdit ? "Update: " : "Insert: ") + "People");
            dialog.getDialogPane().setContent(content);
            applyStyles(dialog.getDialogPane());

            controller.init(diagnosisService, wardService, dialog, initial, isEdit);

            return dialog.showAndWait().orElse(null);
        } catch (IOException e) {
            throw new IllegalStateException("Patient dialog load fault", e);
        }
    }

    private static void applyStyles(DialogPane pane) {
        URL css = PatientDialogFactory.class.getResource("/bd/client/app/styles.css");
        if (css != null) {
            pane.getStylesheets().add(css.toExternalForm());
        }
    }
}

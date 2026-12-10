package bd.client.app.ui.export;

import bd.client.app.MainApplication;
import bd.client.app.model.ExportData;
import bd.client.app.service.MetadataService;
import bd.client.app.service.ReportService;
import bd.client.app.ui.patient.PatientDialogFactory;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;

import java.io.IOException;
import java.net.URL;

public class ExportDialogFactory {
    public static ExportData show(MetadataService metadataService, ReportService reportService) {
        try {
            FXMLLoader loader = new FXMLLoader(PatientDialogFactory.class.getResource("/bd/client/app/export-dialog.fxml"));
            Parent content = loader.load();
            ExportDialogController controller = loader.getController();

            Dialog<ExportData> dialog = new Dialog<>();
            dialog.setTitle("Export report");
            dialog.getDialogPane().setContent(content);
            applyStyles(dialog.getDialogPane());

            controller.init(metadataService, reportService, dialog);

            return dialog.showAndWait().orElse(null);
        } catch (IOException e) {
            throw new IllegalStateException("Patient dialog load fault", e);
        }
    }

    private static void applyStyles(DialogPane pane) {
        URL css = ExportDialogFactory.class.getResource("/bd/client/app/styles.css");
        if (css != null) {
            pane.getStylesheets().add(css.toExternalForm());
        }
    }
}

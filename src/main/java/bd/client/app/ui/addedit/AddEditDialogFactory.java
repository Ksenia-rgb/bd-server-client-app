package bd.client.app.ui.addedit;

import bd.client.app.MainApplication;
import bd.client.app.service.MetadataService;
import bd.client.app.ui.patient.PatientDialogFactory;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;

import java.io.IOException;
import java.net.URL;
import java.util.Map;

public class AddEditDialogFactory {
    public static Map<String, Object> show(MetadataService metadataService, String tableName, Map<String, Object> initial, boolean isEdit) {
        try {
            FXMLLoader loader = new FXMLLoader(PatientDialogFactory.class.getResource("/bd/client/app/add-edit-dialog.fxml"));
            Parent content = loader.load();
            AddEditDialogController controller = loader.getController();

            Dialog<Map<String, Object>> dialog = new Dialog<>();
            dialog.setTitle((isEdit ? "Update: " : "Insert: ") + formatName(tableName));
            dialog.getDialogPane().setContent(content);
            applyStyles(dialog.getDialogPane());

            controller.showEditDialog(metadataService, dialog, tableName, initial, isEdit);

            return dialog.showAndWait().orElse(null);
        } catch (IOException e) {
            throw new IllegalStateException("Dialog load fault", e);
        }
    }

    private static String formatName(String tableName) {
        return tableName.substring(0, 1).toUpperCase() + tableName.substring(1);
    }

    private static void applyStyles(DialogPane pane) {
        URL css = MainApplication.class.getResource("/bd/client/app/styles.css");
        if (css != null) {
            pane.getStylesheets().add(css.toExternalForm());
        }
    }
}

package bd.client.app.ui.dialog;

import bd.client.app.MainApplication;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.stage.Modality;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;

public class AlertDialogFactory {
    private AlertDialogFactory(){}

    public static void show(Window owner, AlertDialogController.Kind kind, String title, String message) {
        createDialog(owner, kind, title, message).showAndWait();
    }

    public static boolean confirm(Window owner, String title, String message) {
        Optional<ButtonType> result = createDialog(owner, AlertDialogController.Kind.CONFIRM, title, message).showAndWait();
        return result
                .filter(bt -> bt.getButtonData() == ButtonBar.ButtonData.OK_DONE)
                .isPresent();
    }

    private static Dialog<ButtonType> createDialog(Window owner, AlertDialogController.Kind kind, String title, String message) {
        try {
            FXMLLoader loader = new FXMLLoader(AlertDialogFactory.class.getResource("/bd/client/app/alert-dialog.fxml"));
            DialogPane pane = loader.load();

            AlertDialogController controller = loader.getController();
            controller.configure(kind, title, message);

            applyStyles(pane);
            pane.getStyleClass().add("app-dialog");
            pane.getButtonTypes().setAll(new ButtonType("OK", ButtonBar.ButtonData.OK_DONE));

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(pane);
            dialog.setTitle(kind.toString());
            if (owner != null) {
                dialog.initOwner(owner);
                dialog.initModality(Modality.WINDOW_MODAL);
            }
            return dialog;
        } catch (IOException e) {
            throw new IllegalStateException("Alert dialog load fault", e);
        }
    }

    private static void applyStyles(DialogPane pane) {
        URL css = MainApplication.class.getResource("/bd/client/app/styles.css");
        if (css != null) {
            pane.getStylesheets().add(css.toExternalForm());
        }
    }
}

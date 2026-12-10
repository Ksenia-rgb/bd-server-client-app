package bd.client.app.ui.user;

import bd.client.app.service.UserService;
import bd.client.app.ui.alert.AlertDialogController;
import bd.client.app.ui.alert.AlertDialogFactory;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;

public class UserDialogFactory {
    public static void show(UserService userService, Window owner) {
        try {
            FXMLLoader loader = new FXMLLoader(UserDialogFactory.class.getResource("/bd/client/app/user-dialog.fxml"));
            DialogPane pane = loader.load();

            Dialog<Boolean> dialog = new Dialog<>();
            dialog.setTitle("Create user");
            dialog.setDialogPane(pane);
            dialog.initOwner(owner);

            applyStyles(pane);

            UserDialogController ctrl = loader.getController();
            ctrl.init(userService, dialog);

            Boolean created = dialog.showAndWait().orElse(null);
            if (Boolean.TRUE.equals(created)) {
                AlertDialogFactory.show(owner, AlertDialogController.Kind.INFO,
                        "Done", "User has been successfully created");
            }
        } catch (IOException e) {
            throw new IllegalStateException("Show user dialog fault", e);
        }
    }

    private static void applyStyles(DialogPane pane) {
        URL css = UserDialogFactory.class.getResource("/bd/client/app/styles.css");
        if (css != null) {
            pane.getStylesheets().add(css.toExternalForm());
        }
    }
}

package bd.client.app.ui.dialog;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.net.URL;

public class AlertDialogController {
    @FXML public ImageView imgIcon;
    @FXML public Label lblTitle;
    @FXML public Label lblMessage;

    public enum Kind {
        ERROR("/bd/client/app/images/error.png"),
        WARNING("/bd/client/app/images/warn.png"),
        CONFIRM("/bd/client/app/images/confirm.png");

        private final String path;

        Kind(String path) {
            this.path = path;
        }

        public String path() {
            return path;
        }
    }

    public void configure(Kind kind, String title, String message) {
        URL url = getClass().getResource(kind.path());
        if (url != null) {
            Image image = new Image(url.toExternalForm(), 48, 48, true, true);
            imgIcon.setImage(image);
        }
        lblTitle.setText(title);
        lblMessage.setText(message);
    }
}

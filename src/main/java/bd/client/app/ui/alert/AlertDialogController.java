package bd.client.app.ui.alert;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.net.URL;

public class AlertDialogController {
    @FXML private ImageView imgIcon;
    @FXML private Label lblTitle;
    @FXML private Label lblMessage;

    public enum Kind {
        ERROR("/bd/client/app/images/error.png"),
        WARNING("/bd/client/app/images/warn.png"),
        INFO("/bd/client/app/images/info.png"),
        CONFIRM("/bd/client/app/images/confirm.png");

        private final String path;

        Kind(String path) {
            this.path = path;
        }

        public String path() {
            return path;
        }
    }

    public void init(Kind kind, String title, String message) {
        URL url = getClass().getResource(kind.path());
        if (url != null) {
            Image image = new Image(url.toExternalForm(), 48, 48, true, true);
            imgIcon.setImage(image);
        }
        lblTitle.setText(title);
        lblMessage.setText(message);
    }
}

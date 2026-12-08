package bd.client.app.ui;

import bd.client.app.MainApplication;
import bd.client.app.exceptions.AuthException;
import bd.client.app.model.UserSession;
import bd.client.app.service.AuthService;
import javafx.animation.PauseTransition;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuthController {
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;
    @FXML private Button btnLogin;

    private final AuthService authService;
    private final MainApplication app;

    private final static Logger log = LoggerFactory.getLogger(AuthController.class);

    public AuthController(MainApplication app) {
        this.authService = new AuthService();
        this.app = app;
    }

    @FXML
    private void onLogin() {
        lblError.setText("");
        btnLogin.setDisable(true);

        handleAction(() -> {
            UserSession session = authService.authenticate(txtUsername.getText(), txtPassword.getText());

            Stage stage = (Stage)btnLogin.getScene().getWindow();
            app.onAuth(stage, session);
        });
        btnLogin.setDisable(false);
    }

    private void handleAction(Runnable action) {
        try {
            action.run();
        } catch (AuthException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error", e);
            showError("An unexpected error has occurred. Please, contact the administrator.");
        }
    }

    private void showError(String text) {
        lblError.setText(text);
        txtPassword.clear();
    }
}

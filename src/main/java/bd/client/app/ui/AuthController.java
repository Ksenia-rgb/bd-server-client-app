package bd.client.app.ui;

import bd.client.app.MainApplication;
import bd.client.app.exceptions.AuthException;
import bd.client.app.model.UserSession;
import bd.client.app.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AuthController {
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;
    @FXML private Button btnLogin;

    private final AuthService authService;
    private final MainApplication app;

    public AuthController(MainApplication app) {
        this.authService = new AuthService();
        this.app = app;
    }

    @FXML private void onLogin() {
        lblError.setText("");
        btnLogin.setDisable(true);

        try {
            UserSession session = authService.authenticate(txtUsername.getText(), txtPassword.getText());

            Stage stage = (Stage)btnLogin.getScene().getWindow();
            app.onAuth(stage, session);
        } catch (AuthException e) {
            lblError.setText(e.getMessage());
            txtPassword.clear();
            txtPassword.requestFocus();
        } finally {
            btnLogin.setDisable(false);
        }
    }
}

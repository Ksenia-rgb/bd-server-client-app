package bd.client.app.ui.user;

import bd.client.app.exceptions.*;
import bd.client.app.model.Role;
import bd.client.app.service.UserService;
import bd.client.app.ui.alert.AlertDialogController;
import bd.client.app.ui.alert.AlertDialogFactory;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class UserDialogController {
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private PasswordField txtPasswordConfirm;
    @FXML private ComboBox<Role> cbRole;

    private UserService userService;
    private Dialog<Boolean> dialog;
    private DialogPane pane;

    public void init(UserService userService, Dialog<Boolean> dialog) {
        this.userService = userService;
        this.dialog = dialog;
        this.pane = dialog.getDialogPane();

        cbRole.getItems().setAll(Role.ADMIN, Role.USER);
        cbRole.getSelectionModel().select(Role.USER);

        ButtonType save = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        pane.getButtonTypes().setAll(save, cancel);

        Button saveBtn = (Button)pane.lookupButton(save);
        saveBtn.getStyleClass().add("primary");

        saveBtn.addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                createUser();
            } catch (ValidationException | BusinessException ex) {
                AlertDialogFactory.show(pane.getScene().getWindow(), AlertDialogController.Kind.WARNING,
                        "Check data", ex.getMessage());
                ev.consume();
            } catch (AppException ex) {
                AlertDialogFactory.show(pane.getScene().getWindow(), AlertDialogController.Kind.ERROR,
                        "Error", ex.getMessage());
                ev.consume();
            }
        });

        dialog.setResultConverter(bt -> bt == save);
    }

    private void createUser() {
        String username = txtUsername.getText();
        String password = txtPassword.getText();
        String confirm = txtPasswordConfirm.getText();

        if (!password.equals(confirm)) {
            throw new ValidationException("Passwords do not match");
        }
        userService.createUser(username, password, cbRole.getValue());

        dialog.setResult(true);
        dialog.close();
    }
}
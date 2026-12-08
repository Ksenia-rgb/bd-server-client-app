package bd.client.app;

import bd.client.app.infrastructure.ConnectionManager;
import bd.client.app.model.UserSession;
import bd.client.app.service.DiagnosisService;
import bd.client.app.service.MetadataService;
import bd.client.app.service.TableDataService;
import bd.client.app.service.WardService;
import bd.client.app.ui.AuthController;
import bd.client.app.ui.MainPageController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class MainApplication extends Application {
    private ConnectionManager connectionManager;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/bd/client/app/auth-page.fxml"));
        fxmlLoader.setControllerFactory(cl -> new AuthController(this));

        Scene scene = new Scene(fxmlLoader.load(), 400, 300);
        applyStyles(scene);

        stage.setTitle("Hospital Database: Login");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        if (connectionManager != null) {
            connectionManager.shutdown();
            connectionManager = null;
        }
    }

    public void onAuth(Stage stage, UserSession session) {
        this.connectionManager = session.connectionManager();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("main-page.fxml"));
            loader.setControllerFactory(cl -> {
                if (cl == MainPageController.class) {
                    MetadataService metadataService = new MetadataService(session);
                    TableDataService tableDataService = new TableDataService(metadataService, session);
                    DiagnosisService diagnosisService = new DiagnosisService(session);
                    WardService wardService = new WardService(session);
                    return new MainPageController(session, metadataService, tableDataService, diagnosisService, wardService);
                }
                return null;
            });
            Scene scene = new Scene(loader.load(), 800, 600);
            applyStyles(scene);
            stage.setScene(scene);
            stage.setTitle("Hospital Database");
        } catch (IOException e) {
            throw new IllegalStateException("Main page load error", e);
        }
    }

    public static void main(String[] args) {
        try {
            launch(args);
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.exit(0);
    }

    private static void applyStyles(Scene scene) {
        URL css = MainApplication.class.getResource("/bd/client/app/styles.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
    }
}

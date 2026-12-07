package bd.client.app;

import bd.client.app.infrastructure.ConnectionManager;
import bd.client.app.model.UserSession;
import bd.client.app.service.MetadataService;
import bd.client.app.service.TableDataService;
import bd.client.app.ui.AuthController;
import bd.client.app.ui.MainPageController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApplication extends Application {
    private ConnectionManager connectionManager;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("auth-page.fxml"));
        fxmlLoader.setControllerFactory(cl -> new AuthController(this));
        stage.setTitle("Hospital Database: Login");
        stage.setScene(new Scene(fxmlLoader.load(), 800, 600));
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
                    MetadataService metadataService = new MetadataService(connectionManager);
                    TableDataService tableDataService = new TableDataService(connectionManager, metadataService);
                    return new MainPageController(metadataService, tableDataService, session);
                }
                return null;
            });
            stage.setScene(new Scene(loader.load(), 800, 600));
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
}

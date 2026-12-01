package bd.client.app;

import bd.client.app.infrastructure.ConnectionManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("main-page.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 700, 600);
        stage.setTitle("Hospital");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        ConnectionManager.shutdownUserConnection();
        ConnectionManager.shutdownAdminConnection();
    }

    public static void main(String[] args) {
        try {
            ConnectionManager.initUserPool();
            ConnectionManager.initAdminPool();
            launch(args);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            ConnectionManager.shutdownUserConnection();
            ConnectionManager.shutdownAdminConnection();
        }
    }
}

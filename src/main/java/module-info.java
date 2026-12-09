module bd.clent.app {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;
    requires com.zaxxer.hikari;
    requires org.apache.poi.ooxml;
    requires io.github.cdimascio.dotenv.java;
    requires jdk.jshell;
    requires org.slf4j;
    requires javafx.graphics;
    requires java.base;
    requires javafx.base;
    requires jbcrypt;
    // requires org.apache.poi.poi;

    opens bd.client.app to javafx.fxml;
    opens bd.client.app.ui to javafx.fxml;
    exports bd.client.app;
    opens bd.client.app.ui.alert to javafx.fxml;
    opens bd.client.app.ui.patient to javafx.fxml;
    opens bd.client.app.ui.addedit to javafx.fxml;
    opens bd.client.app.ui.export to javafx.fxml;
    opens bd.client.app.ui.user to javafx.fxml;
    exports bd.client.app.ui;
}

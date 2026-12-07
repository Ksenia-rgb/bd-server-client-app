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
    requires bd.clent.app;
    // requires org.apache.poi.poi;

    opens bd.client.app to javafx.fxml;
    opens bd.client.app.ui to javafx.fxml;
    exports bd.client.app;
}

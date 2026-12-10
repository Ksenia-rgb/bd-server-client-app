package bd.client.app.ui;

import bd.client.app.model.WardOccupancy;
import bd.client.app.service.WardService;
import bd.client.app.ui.alert.AlertDialogController;
import bd.client.app.ui.alert.AlertDialogFactory;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.net.URL;
import java.util.List;

public class WardOccupancyDialog {
    public static void show(WardService wardService, Window owner) {
        List<WardOccupancy> data = wardService.getOccupancy();

        if (data.isEmpty()) {
            AlertDialogFactory.show(owner, AlertDialogController.Kind.INFO,
                    "Wards occupancy", "There are no wards in database");
            return;
        }

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Ward");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Occupancy, %");
        yAxis.setAutoRanging(true);
        yAxis.setForceZeroInRange(true);

        XYChart.Series<String, Number> occupancySeries = new XYChart.Series<>();

        for (WardOccupancy w : data) {
            occupancySeries.getData().add(new XYChart.Data<>(w.name(), w.fillRatio()));
        }

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Wards occupancy");
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setCategoryGap(20);
        chart.getData().addAll(occupancySeries);

        applyBarStyleClass(occupancySeries, "bar-occupied");

        BorderPane root = new BorderPane(chart);
        root.setPadding(new Insets(16));

        Scene scene = new Scene(root, 600, 400);
        applyStyles(scene);
        applyChartStyles(scene);

        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setTitle("Wards occupancy");
        stage.setScene(scene);
        stage.show();
    }

    private static void applyBarStyleClass(XYChart.Series<String, Number> series, String styleClass) {
        for (XYChart.Data<String, Number> d : series.getData()) {
            if (d.getNode() != null) {
                d.getNode().getStyleClass().add(styleClass);
            }
        }
    }

    private static void applyStyles(Scene scene) {
        URL css = WardOccupancyDialog.class.getResource("/bd/client/app/styles.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
    }

    private static void applyChartStyles(Scene scene) {
        URL css = WardOccupancyDialog.class.getResource("/bd/client/app/charts.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
    }
}

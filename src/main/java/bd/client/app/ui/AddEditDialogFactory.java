package bd.client.app.ui;

import bd.client.app.exceptions.ValidationException;
import bd.client.app.model.ColumnInfo;
import bd.client.app.service.MetadataService;
import bd.client.app.ui.dialog.AlertDialogController;
import bd.client.app.ui.dialog.AlertDialogFactory;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Window;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.Types;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class AddEditDialogFactory {
    private static MetadataService metadataService = null;

    private AddEditDialogFactory(){};

    public static void set(MetadataService ms) {
        metadataService = ms;
    }

    public static Map<String, Object> showEditDialog(String tableName, Map<String, Object> initial, boolean isEdit) {
        if (metadataService == null) {
            throw new ValidationException("Metadata service was not initialized");
        }

        List<ColumnInfo> allColumns = metadataService.getColumns(tableName);
        Set<String> pkNames = metadataService.getPrimaryKeyColumns(tableName).stream()
                .map(ColumnInfo::name)
                .collect(Collectors.toSet());

        Dialog<Map<String, Object>> dialog = new Dialog<>();
        dialog.setTitle((isEdit ? "Update: " : "Insert: ") + formatName(tableName));
        dialog.setResizable(true);

        DialogPane pane = dialog.getDialogPane();
        applyStyles(pane);
        pane.getStyleClass().add("app-dialog");

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);
        pane.lookupButton(saveBtn).getStyleClass().add("primary");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(16, 16, 8, 16));

        ColumnConstraints c0 = new ColumnConstraints();
        c0.setMinWidth(130);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c0, c1);

        int row = 1;

        Label title = new Label((isEdit ? "Update: " : "Insert: ") + formatName(tableName));
        title.getStyleClass().add("app-title");
        grid.add(title, 0, 0, 2, 1);
        row++;

        Label subtitle = new Label("Enter new values for row");
        subtitle.getStyleClass().add("muted");
        grid.add(subtitle, 0, row, 2, 1);
        row++;

        Separator sep = new Separator();
        sep.setPadding(new Insets(4, 0, 4, 0));
        grid.add(sep, 0, row, 2, 1);
        row++;

        Map<String, Control> inputs = new LinkedHashMap<>();
        for (ColumnInfo columnInfo : allColumns) {
            if (!isEdit && (columnInfo.autoIncrement() || columnInfo.generated())) {
                continue;
            }

            Label label = new Label(formatField(columnInfo.name()));
            label.getStyleClass().add("form-label");
            Control input = createInput(columnInfo);

            if (isEdit && initial != null) {
                fillInput(input, initial.get(columnInfo.name()), columnInfo);
            }
            if (isEdit && pkNames.contains(columnInfo.name())) {
                input.setDisable(true);
            }

            inputs.put(columnInfo.name(), input);
            grid.add(label, 0, row);
            grid.add(input, 1, row);
            row++;
        }

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setPrefViewportHeight(400);
        dialog.getDialogPane().setContent(scroll);
        dialog.getDialogPane().setPrefWidth(500);

        Button okButton = (Button)dialog.getDialogPane().lookupButton(saveBtn);
        okButton.getStyleClass().add("primary");
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                collectValues(allColumns, inputs);
            } catch (ValidationException e) {
                Window window = dialog.getDialogPane().getScene().getWindow();
                AlertDialogFactory.show(window, AlertDialogController.Kind.WARNING, "Check data", e.getMessage());
                event.consume();
            }
        });

        dialog.setResultConverter(btn -> btn == saveBtn ? collectValues(allColumns, inputs) : null);
        return dialog.showAndWait().orElse(null);
    }

    private static Control createInput(ColumnInfo columnInfo) {
        return switch (columnInfo.jdbcType()) {
            case Types.BOOLEAN, Types.BIT -> new CheckBox();
            case Types.DATE -> new DatePicker();
            case Types.INTEGER, Types.SMALLINT, Types.BIGINT -> numberField();
            case Types.NUMERIC, Types.DECIMAL, Types.REAL, Types.FLOAT, Types.DOUBLE -> decimalField();
            default -> new TextField();
        };
    }

    private static TextField numberField() {
        TextField textField = new TextField();
        textField.setTextFormatter(new TextFormatter<>(
                ch -> ch.getControlNewText().matches("-?\\d*") ? ch : null
        ));
        return textField;
    }

    private static TextField decimalField() {
        TextField textField = new TextField();
        textField.setTextFormatter(new TextFormatter<>(
                ch -> ch.getControlNewText().matches("-?\\d*(\\.\\d*)?") ? ch : null
        ));
        return textField;
    }

    private static void fillInput(Control input, Object value, ColumnInfo col) {
        if (input instanceof  TextField tf) {
            tf.setText(value == null ? "" : String.valueOf(value));
        } else if (input instanceof  CheckBox cb) {
            cb.setSelected(Boolean.TRUE.equals(value));
        } else if (input instanceof  DatePicker dp) {
            if (value instanceof LocalDate ld) {
                dp.setValue(ld);
            } else if (value instanceof java.sql.Date jd) {
                dp.setValue(jd.toLocalDate());
            } else if (value instanceof  java.sql.Timestamp ts) {
                dp.setValue(ts.toLocalDateTime().toLocalDate());
            }
        }
    }

    private static Map<String, Object> collectValues(List<ColumnInfo> columns, Map<String, Control> inputs) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (ColumnInfo columnInfo : columns) {
            Control input = inputs.get(columnInfo.name());
            if (input == null) {
                continue;
            }

            Object value = readInput(input, columnInfo);
            if (value == null) {
                throw new ValidationException("Field \"" + formatField(columnInfo.name()) + "\" is mandatory");
            }
            result.put(columnInfo.name(), value);
        }
        return result;
    }

    private static Object readInput(Control input, ColumnInfo columnInfo) {
        if (input instanceof TextField tf) {
            String text = tf.getText();
            if (text == null || text.isBlank()) {
                return null;
            }
            return convertToType(text.trim(), columnInfo);
        }
        if (input instanceof  CheckBox cb) {
            return cb.isSelected();
        }
        if (input instanceof  DatePicker dp) {
            return dp.getValue();
        }
        return null;
    }

    private static Object convertToType(String text, ColumnInfo columnInfo) {
        try {
            return switch (columnInfo.jdbcType()) {
                case Types.INTEGER, Types.SMALLINT -> Integer.parseInt(text);
                case Types.BIGINT -> Long.parseLong(text);
                case Types.NUMERIC, Types.DECIMAL -> new BigDecimal(text);
                case Types.REAL -> Float.parseFloat(text);
                case Types.FLOAT, Types.DOUBLE -> Double.parseDouble(text);
                default -> text;
            };
        } catch (NumberFormatException e) {
            throw new ValidationException("Field \"" + formatField(columnInfo.name()) + "\" has incorrect format");
        }
    }

    private static String formatName(String tableName) {
        return tableName.substring(0, 1).toUpperCase() + tableName.substring(1);
    }

    private static String formatField(String field) {
        return formatName(field).replace('_', ' ');
    }

    private static void applyStyles(DialogPane pane) {
        URL css = AddEditDialogFactory.class.getResource("/bd/client/app/styles.css");
        if (css != null) {
            pane.getStylesheets().add(css.toExternalForm());
        }
    }
}

package bank.gui;

import javafx.geometry.Insets;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.GridPane;

public class GuiUtil {

    public static GridPane newForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(20));
        return form;
    }

    public static void addRow(GridPane form, int row, String label, Control field) {
        field.setPrefWidth(280);
        form.add(new Label(label), 0, row);
        form.add(field, 1, row);
    }

    public static Label newMessage() {
        Label message = new Label();
        message.setWrapText(true);
        message.setMaxWidth(400);
        return message;
    }

    public static void showOk(Label label, String text) {
        label.setStyle("-fx-text-fill: green;");
        label.setText(text);
    }

    public static void showError(Label label, String text) {
        label.setStyle("-fx-text-fill: red;");
        label.setText(text);
    }

    public static void clear(TextInputControl... fields) {
        for (TextInputControl f : fields) {
            f.clear();
        }
    }
}
package bank.gui;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneManager {

private static Stage stage;

public static void init(Stage primaryStage) {
stage = primaryStage;
}

public static void show(Parent root) {
if (stage.getScene() == null) {
stage.setScene(new Scene(root, 900, 600));
} else {
stage.getScene().setRoot(root);
}
stage.show();
}
}
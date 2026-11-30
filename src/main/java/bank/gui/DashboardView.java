package bank.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class DashboardView {

public static Parent create(String username) {
Label welcome = new Label("Welcome, " + username);
welcome.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

Label note = new Label("Dashboard coming soon");

Button logout = new Button("Logout");
logout.setOnAction(e -> SceneManager.show(LoginView.create()));

VBox box = new VBox(12, welcome, note, logout);
box.setAlignment(Pos.CENTER);
box.setPadding(new Insets(30));

return new StackPane(box);
}
}
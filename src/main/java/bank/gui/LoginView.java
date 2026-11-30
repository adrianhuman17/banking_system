package bank.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class LoginView {

public static Parent create() {
Label title = new Label("Banking System Login");
title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

TextField username = new TextField();
username.setPromptText("Username");

PasswordField password = new PasswordField();
password.setPromptText("Password");

Label message = new Label();
message.setStyle("-fx-text-fill: red;");

Button login = new Button("Login");
login.setDefaultButton(true);
login.setOnAction(e -> {
if (username.getText().isBlank() || password.getText().isBlank()) {
message.setText("Please enter both username and password.");
return;
}
SceneManager.show(DashboardView.create(username.getText()));
});

VBox box = new VBox(12, title, username, password, login, message);
box.setAlignment(Pos.CENTER);
box.setPadding(new Insets(30));
box.setMaxWidth(320);

return new StackPane(box);
}
}
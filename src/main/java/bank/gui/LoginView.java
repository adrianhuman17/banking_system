package bank.gui;

import bank.controller.LoginController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class LoginView {

    public static Parent create() {
        LoginController controller = new LoginController();

        Label title = new Label("Banking System Login");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        ChoiceBox<String> role = new ChoiceBox<>();
        role.getItems().addAll("Customer", "Staff");
        role.setValue("Customer");
        role.setMaxWidth(Double.MAX_VALUE);

        TextField username = new TextField();
        username.setPromptText("Username");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        Label message = GuiUtil.newMessage();

        Button login = new Button("Login");
        login.setDefaultButton(true);
        login.setOnAction(e -> {
            try {
                if ("Staff".equals(role.getValue())) {
                    controller.loginStaff(username.getText(), password.getText());
                    SceneManager.show(StaffView.create());
                } else {
                    controller.loginCustomer(username.getText(), password.getText());
                    SceneManager.show(CustomerView.create());
                }
            } catch (RuntimeException ex) {
                GuiUtil.showError(message, ex.getMessage());
            }
        });

        Label hint = new Label("Staff demo login: admin / admin123");
        hint.setStyle("-fx-text-fill: gray;");

        VBox box = new VBox(12, title, role, username, password, login, message, hint);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));
        box.setMaxWidth(320);

        return new StackPane(box);
    }
}
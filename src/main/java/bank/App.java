package bank;

import bank.gui.LoginView;
import bank.gui.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

@Override
public void start(Stage stage) {
SceneManager.init(stage);
stage.setTitle("Banking System");
SceneManager.show(LoginView.create());
}

public static void main(String[] args) {
launch(args);
}
}
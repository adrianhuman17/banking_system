package bank;

import bank.controller.AppContext;
import bank.controller.InterestController;
import bank.gui.LoginView;
import bank.gui.SceneManager;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.util.Duration;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        AppContext.initialise();

        SceneManager.init(stage);
        stage.setTitle("Banking System");
        SceneManager.show(LoginView.create());

        InterestController interest = new InterestController();
        interest.payInterestIfDue();

        Timeline timer = new Timeline(new KeyFrame(Duration.minutes(1), e -> interest.payInterestIfDue()));
        timer.setCycleCount(Animation.INDEFINITE);
        timer.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
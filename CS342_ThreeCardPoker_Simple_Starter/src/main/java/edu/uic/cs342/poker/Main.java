package edu.uic.cs342.poker;

import edu.uic.cs342.poker.service.GameService;
import edu.uic.cs342.poker.ui.SceneNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        SceneNavigator navigator = new SceneNavigator(stage, new GameService());
        navigator.showWelcome();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
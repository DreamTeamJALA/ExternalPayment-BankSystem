package org.jala.university;

import javafx.application.Application;
import javafx.stage.Stage;
import org.jala.university.presentation.MainView;

/**
 * Main application launcher for the External Payment Module.
 * Delegates initialization to MainView.
 */
public class MainApp extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public final void start(Stage stage) {
        try {
            new MainView().start(stage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

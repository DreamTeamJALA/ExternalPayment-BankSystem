package org.jala.university.presentation;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import org.jala.university.commons.presentation.ViewSwitcher;

/**
 * Main entry point for the External Payment Module application.
 * Initializes the primary stage and switches to the main view.
 */
public final class MainView extends Application {

    @Override
    public void start(Stage primaryStage) {
        Scene scene = new Scene(new Pane());
        ViewSwitcher.setup(primaryStage, scene);
        ViewSwitcher.switchTo(ExternalPaymentView.MAIN.getView());

        primaryStage.setTitle("External Payment Module Application");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}

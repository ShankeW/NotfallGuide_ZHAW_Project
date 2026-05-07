package ch.notfallguide;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX entry point for NotfallGuide.
 */
public class NotfallGuide extends Application {

    /**
     * Creates an instance for this class.
     */
    public NotfallGuide(){}

    /**
     * Starts the JavaFX application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Shows the first scene.
     *
     * @param stage primary stage
     */
    @Override
    public void start(Stage stage) {
        stage.setTitle("NotfallGuide");
        stage.setResizable(false);
        SceneManager.setStage(stage);
        SceneManager.switchToHome();
    }

}

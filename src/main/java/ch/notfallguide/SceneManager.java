package ch.notfallguide;

import ch.notfallguide.controller.GuidePageController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Switches between the JavaFX scenes used by the application.
 */
public class SceneManager {

    private static final Logger LOGGER = Logger.getLogger(SceneManager.class.getName());
    private static Stage stage;

    /**
     * Creates an instance for this class.
     */
    public SceneManager(){}

    /**
     * Sets the primary JavaFX stage.
     *
     * @param primaryStage primary stage
     */
    public static void setStage(Stage primaryStage) {
        stage = primaryStage;
    }

    /**
     * Shows the home page.
     */
    public static void switchToHome() {
        if (stage == null) {
            LOGGER.warning("Cannot switch scene because the stage has not been set.");
            return;
        }

        try {
            ResourceBundle resource = ResourceBundle.getBundle("home", LanguageSelector.getCurrentLocale());
            FXMLLoader loader = new FXMLLoader(NotfallGuide.class.getResource("homepage.fxml"), resource);

            Scene scene = new Scene(loader.load(), AppConstants.APP_WIDTH, AppConstants.APP_HEIGHT);

            stage.setScene(scene);
            stage.sizeToScene();
            stage.show();
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to load home FXML resource.", e);
        }
    }

    /**
     * Shows the guide page for the given node.
     *
     * @param nodeID node to open
     */
    public static void switchToGuide(String nodeID) {
        if (stage == null) {
            LOGGER.warning("Cannot switch scene because the stage has not been set.");
            return;
        }

        try {
            ResourceBundle resource = ResourceBundle.getBundle("guide", LanguageSelector.getCurrentLocale());
            FXMLLoader loader = new FXMLLoader(NotfallGuide.class.getResource("guidepage.fxml"), resource);
            Scene scene = new Scene(loader.load(), AppConstants.APP_WIDTH, AppConstants.APP_HEIGHT);

            stage.setScene(scene);
            stage.sizeToScene();

            GuidePageController guidePageController = loader.getController();
            guidePageController.setResourceBundle(resource);
            guidePageController.buildPage(nodeID, true);

            stage.show();
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to load guide FXML resource.", e);
        }
    }
}

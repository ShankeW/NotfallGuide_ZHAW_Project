package ch.notfallguide;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ch.notfallguide.controller.GuidePageController;

import java.io.IOException;
import java.util.ResourceBundle;

public class SceneManager {
    private static Stage stage;
    public static void setStage(Stage s){
        stage = s;
    }

    public static void switchToHome(){
        try {
            ResourceBundle resource = ResourceBundle.getBundle("home", LanguageSelector.getCurrentLocale());
            FXMLLoader loader = new FXMLLoader(NotfallGuide.class.getResource("homepage.fxml"),resource);

            Scene scene = new Scene(loader.load());

            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Failed to load FXML resource: " + e.getMessage());
        }
        stage.show();//load main window
    }

    public static void switchToGuide(String nodeID){
        try {
            ResourceBundle resource = ResourceBundle.getBundle("guide", LanguageSelector.getCurrentLocale());
            FXMLLoader loader = new FXMLLoader(NotfallGuide.class.getResource("guidepage.fxml"), resource);
            Scene scene = new Scene(loader.load());

            stage.setScene(scene);

            GuidePageController guidePageController = loader.getController();
            guidePageController.setResourceBundle(resource);
            guidePageController.buildPage(nodeID, true);

            stage.show();
        } catch (IOException e) {
            System.err.println("Failed to load FXML resource: " + e.getMessage());
        }
        stage.show();//load main window
    }
}

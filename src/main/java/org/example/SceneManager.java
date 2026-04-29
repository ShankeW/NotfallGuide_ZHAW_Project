package org.example;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.controller.GuidePageController;
import org.example.controller.HomePageController;
import org.example.model.LanguageSelector;

import java.util.ResourceBundle;

public class SceneManager {
    private static Stage stage;
    public static void setStage(Stage s){
        stage = s;
    }

    public static void switchToHome(){
        try {
            ResourceBundle resource = ResourceBundle.getBundle("home", LanguageSelector.getCurrentLocale());
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("homepage.fxml"),resource);

            Scene scene = new Scene(loader.load());

            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            System.out.println("Failed to load FXML resource: " + e.getMessage());
        }
        stage.show();//load main window
    }

    public static void switchToGuide(String nodeID){
        try {
            ResourceBundle resource = ResourceBundle.getBundle("guide", LanguageSelector.getCurrentLocale());
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("guidepage.fxml"), resource);
            Scene scene = new Scene(loader.load());

            stage.setScene(scene);

            GuidePageController guidePageController = loader.getController();
            //Workaround
            guidePageController.setResourceBundle(resource);
            guidePageController.buildPage(nodeID);

            stage.show();
        } catch (Exception e) {
            System.out.println("Failed to load FXML resource: " + e.getMessage());
        }
        stage.show();//load main window
    }
}

package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;


//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main extends Application {
    static void main() {
        launch();
    }

    @Override
    public void start(Stage stage) throws Exception {
        homeWindow(stage);
    }
    private void homeWindow(Stage stage){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("homepage.fxml"));
            Pane rootNode = loader.load();

            Scene scene = new Scene(rootNode);
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            System.out.println("Failed to load FXML resource: " + e.getMessage());
        }
        stage.show();//load main window
    }

}

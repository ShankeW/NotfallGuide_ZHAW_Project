package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import org.example.SceneManager;

public class HomePageController {
    @FXML private Button helpMe;
    @FXML private Button helpOther;

    private final String helpMeNodeid = "";
    private final String helpOtherNodeid = "";

    public void initialize() {
        helpMe.setOnMouseClicked(mouseEvent -> {
            openGuidePage(helpMeNodeid);
        });
        helpOther.setOnMouseClicked(mouseEvent -> {
            openGuidePage(helpOtherNodeid);
        });
    }

    private void openGuidePage(String nodeID){
        SceneManager.switchToGuide(nodeID);
    }

}

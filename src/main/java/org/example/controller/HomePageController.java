package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.SceneManager;

public class HomePageController {
    @FXML private Button helpMe;
    @FXML private Button helpOther;

    private final String helpMeNodeid = "Nodeid";
    private final String helpOtherNodeid = "Nodeid2";

    public void initialize() {
        helpMe.setOnMouseClicked(mouseEvent -> openGuidePage(helpMeNodeid));
        helpOther.setOnMouseClicked(mouseEvent -> openGuidePage(helpOtherNodeid));
    }

    private void openGuidePage(String nodeID){
        SceneManager.switchToGuide(nodeID);
    }

}

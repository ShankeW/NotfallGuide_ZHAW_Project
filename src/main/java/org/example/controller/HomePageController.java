package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.SceneManager;
import org.example.model.LanguageSelector;

import java.util.Locale;
import java.util.ResourceBundle;

public class HomePageController {

    @FXML private Label titleLabel;
    @FXML private Button helpMeButton;
    @FXML private Button helpOtherButton;
    @FXML private Button languageButton;

    private final String helpMeNodeid = "Nodeid";
    private final String helpOtherNodeid = "Nodeid2";

    public void initialize() {
        helpMeButton.setOnMouseClicked(mouseEvent -> openGuidePage(helpMeNodeid));
        helpOtherButton.setOnMouseClicked(mouseEvent -> openGuidePage(helpOtherNodeid));
        languageButton.setOnMouseClicked(mouseEvent -> switchLanguage());
    }

    public void switchLanguage(){
        LanguageSelector.cycleLocale();
        updateTexts();
    }

    private void updateTexts() {
        ResourceBundle bundle = ResourceBundle.getBundle("home", LanguageSelector.getCurrentLocale());

        titleLabel.setText(bundle.getString("home.title"));
        helpMeButton.setText(bundle.getString("home.helpMe"));
        helpOtherButton.setText(bundle.getString("home.helpOther"));
        languageButton.setText(bundle.getString("home.language"));
    }

    private void openGuidePage(String nodeID){
        SceneManager.switchToGuide(nodeID);
    }

}

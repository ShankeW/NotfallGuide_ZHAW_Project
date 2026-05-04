package ch.notfallguide.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import ch.notfallguide.SceneManager;
import ch.notfallguide.LanguageSelector;

import java.util.Locale;
import java.util.ResourceBundle;

public class HomePageController {

    @FXML private Label titleLabel;
    @FXML private Button helpMeButton;
    @FXML private Button helpOtherButton;
    @FXML private MenuButton languageMenuButton;

    private final String helpMeNodeid = "Nodeid";
    private final String helpOtherNodeid = "Nodeid2";

    public void initialize() {
        helpMeButton.setOnMouseClicked(mouseEvent -> openGuidePage(helpMeNodeid));
        helpOtherButton.setOnMouseClicked(mouseEvent -> openGuidePage(helpOtherNodeid));
        addLanguageMenuButtonMenuItems();
    }

    private void addLanguageMenuButtonMenuItems(){
        for (Locale locale : LanguageSelector.getSupportedLanguages()){
            MenuItem languageMenuItem = new MenuItem();
            languageMenuItem.setText(locale.getDisplayLanguage(locale));
            languageMenuItem.setOnAction(mouseEvent -> switchLanguage(locale));
            languageMenuItem.getStyleClass().add("menu-button-item");
            languageMenuButton.getItems().add(languageMenuItem);
        }
    }

    public void switchLanguage(Locale locale){
        LanguageSelector.switchLocale(locale);
        updateTexts();
    }

    private void updateTexts() {
        ResourceBundle bundle = ResourceBundle.getBundle("home", LanguageSelector.getCurrentLocale());

        titleLabel.setText(bundle.getString("home.title"));
        helpMeButton.setText(bundle.getString("home.helpMe"));
        helpOtherButton.setText(bundle.getString("home.helpOther"));
        languageMenuButton.setText(bundle.getString("home.language"));
    }

    private void openGuidePage(String nodeID){
        SceneManager.switchToGuide(nodeID);
    }

}
